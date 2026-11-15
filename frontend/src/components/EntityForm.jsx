import { useId, useState } from 'react'
import Button from './Button'

const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

const optValue = (o) => (typeof o === 'object' ? o.value : o)
const optLabel = (o) => (typeof o === 'object' ? o.label : o)

/**
 * Generic form driven by a `fields` config.
 * field: { name, label, type: text|email|number|date|select, options, required,
 *          numeric, min, max, full, placeholder }
 */
export default function EntityForm({ fields, initial, onSubmit, onCancel, submitLabel = 'Save', validate }) {
  const formId = useId()
  const [values, setValues] = useState(() => {
    const v = {}
    fields.forEach((f) => {
      const x = initial?.[f.name]
      v[f.name] = x === undefined || x === null ? '' : String(x)
    })
    return v
  })
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)
  const [serverError, setServerError] = useState('')

  const set = (name, val) => {
    setValues((p) => ({ ...p, [name]: val }))
    if (errors[name]) setErrors((p) => ({ ...p, [name]: undefined }))
  }

  const submit = async (e) => {
    if (saving) return
    e.preventDefault()
    const errs = {}
    fields.forEach((f) => {
      const val = values[f.name].trim()
      if (f.required && !val) errs[f.name] = `${f.label} is required`
      else if (val && f.type === 'email' && !EMAIL.test(val)) errs[f.name] = 'Enter a valid email address'
      else if (val && f.type === 'number') {
        const n = Number(val)
        if (Number.isNaN(n)) errs[f.name] = 'Enter a number'
        else if (f.min !== undefined && n < f.min) errs[f.name] = `Must be at least ${f.min}`
        else if (f.max !== undefined && n > f.max) errs[f.name] = `Must be at most ${f.max}`
      }
    })

    const out = {}
    fields.forEach((f) => {
      const val = values[f.name].trim()
      out[f.name] = f.type === 'number' || f.numeric ? (val === '' ? '' : Number(val)) : val
    })

    if (!Object.keys(errs).length && validate) Object.assign(errs, validate(out) || {})
    setErrors(errs)
    if (Object.keys(errs).length) return
    setSaving(true)
    setServerError('')
    try { await onSubmit(out) } catch (e) { setServerError(e.message) } finally { setSaving(false) }
  }

  return (
    <form id={formId} onSubmit={submit} noValidate className="form">
      {serverError && <p className="error-text" role="alert">{serverError}</p>}
      <div className="form-grid">
        {fields.map((f) => {
          const id = `${formId}-${f.name}`
          const err = errors[f.name]
          return (
            <div key={f.name} className={`field ${f.full ? 'full' : ''}`}>
              <label htmlFor={id} className="label">
                {f.label}
                {f.required && <span className="req"> *</span>}
              </label>
              {f.type === 'select' ? (
                <select
                  id={id}
                  className={`input select-input ${err ? 'invalid' : ''}`}
                  value={values[f.name]}
                  onChange={(e) => set(f.name, e.target.value)}
                  aria-invalid={Boolean(err)}
                >
                  <option value="">Select…</option>
                  {f.options.map((o) => (
                    <option key={optValue(o)} value={optValue(o)}>
                      {optLabel(o)}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  id={id}
                  className={`input ${err ? 'invalid' : ''}`}
                  type={f.type || 'text'}
                  value={values[f.name]}
                  placeholder={f.placeholder}
                  min={f.min}
                  max={f.max}
                  onChange={(e) => set(f.name, e.target.value)}
                  aria-invalid={Boolean(err)}
                />
              )}
              {err && <span className="error-text">{err}</span>}
            </div>
          )
        })}
      </div>
      <div className="form-actions">
        {onCancel && <Button variant="secondary" onClick={onCancel}>
          Cancel
        </Button>}
        <Button type="submit" disabled={saving}>{saving ? 'Saving…' : submitLabel}</Button>
      </div>
    </form>
  )
}
