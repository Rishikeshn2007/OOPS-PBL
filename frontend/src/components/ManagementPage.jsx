import { useEffect, useMemo, useState } from 'react'
import { useData } from '../context/DataContext'
import { useAuth } from '../context/AuthContext'
import { PageHeader, EmptyState } from './ui'
import Button from './Button'
import Modal, { ConfirmDialog } from './Modal'
import EntityForm from './EntityForm'
import DataTable from './DataTable'
import { SearchInput, FilterSelect, Pager } from './Toolbar'

const PAGE_SIZE = 8

/**
 * Reusable CRUD page: search + filters + table + add/edit modal + delete confirm.
 * Every management module (Students, Faculty, Courses, Resources, Activities) is a config for this.
 */
export default function ManagementPage({
  title,
  lead,
  accent,
  description,
  collection,
  singular,
  columns,
  fields,
  filters = [],
  searchKeys,
  searchPlaceholder,
}) {
  const { state, add, update, remove } = useData()
  const { user } = useAuth()
  const canManage = user.role === 'ADMIN'
  const items = state[collection]

  const [query, setQuery] = useState('')
  const [fv, setFv] = useState({})
  const [page, setPage] = useState(1)
  const [editor, setEditor] = useState(null) // { item } — item null => create
  const [toDelete, setToDelete] = useState(null)

  const filterOptions = useMemo(
    () =>
      filters.map((f) => ({
        ...f,
        options: f.options || [...new Set(items.map((i) => i[f.key]))].filter(Boolean).sort(),
      })),
    [filters, items],
  )

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase()
    return items.filter((item) => {
      if (q && !searchKeys.some((k) => String(item[k] ?? '').toLowerCase().includes(q))) return false
      return filters.every((f) => !fv[f.key] || String(item[f.key]) === fv[f.key])
    })
  }, [items, query, fv, filters, searchKeys])

  useEffect(() => setPage(1), [query, fv])

  const pages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE))
  const current = Math.min(page, pages)
  const rows = filtered.slice((current - 1) * PAGE_SIZE, current * PAGE_SIZE)
  const hasFilters = query || Object.values(fv).some(Boolean)

  const save = async (values) => {
    if (editor.item) await update(collection, editor.item.id, values)
    else await add(collection, values)
    setEditor(null)
  }

  return (
    <>
      <PageHeader
        title={title}
        lead={lead}
        accent={accent}
        description={description}
        actions={
          canManage && <Button icon="plus" onClick={() => setEditor({ item: null })}>
            Add {singular}
          </Button>
        }
      />

      <div className="toolbar">
        <SearchInput value={query} onChange={setQuery} placeholder={searchPlaceholder || `Search ${title.toLowerCase()}…`} />
        <div className="toolbar-filters">
          {filterOptions.map((f) => (
            <FilterSelect
              key={f.key}
              label={f.label}
              options={f.options}
              value={fv[f.key] || ''}
              onChange={(v) => setFv((p) => ({ ...p, [f.key]: v }))}
            />
          ))}
          {hasFilters && (
            <button
              type="button"
              className="link-btn"
              onClick={() => {
                setQuery('')
                setFv({})
              }}
            >
              Clear
            </button>
          )}
        </div>
      </div>

      {rows.length ? (
        <>
          <DataTable columns={columns} rows={rows} onEdit={canManage ? (r) => setEditor({ item: r }) : null} onDelete={canManage ? setToDelete : null} />
          <Pager page={current} pages={pages} total={filtered.length} shown={rows.length} onPage={setPage} />
        </>
      ) : (
        <div className="card">
          <EmptyState
            title={items.length ? 'No results found' : `No ${title.toLowerCase()} yet`}
            text={items.length ? 'Try a different search or clear the filters.' : `Add your first ${singular.toLowerCase()} to get started.`}
            action={
              canManage && !items.length && (
                <Button icon="plus" onClick={() => setEditor({ item: null })}>
                  Add {singular}
                </Button>
              )
            }
          />
        </div>
      )}

      {editor && (
        <Modal title={editor.item ? `Edit ${singular}` : `Add ${singular}`} onClose={() => setEditor(null)}>
          <EntityForm
            fields={fields}
            initial={editor.item}
            submitLabel={editor.item ? 'Save changes' : `Add ${singular}`}
            onSubmit={save}
            onCancel={() => setEditor(null)}
          />
        </Modal>
      )}

      {toDelete && (
        <ConfirmDialog
          title={`Delete ${singular}`}
          message={`“${toDelete.name || toDelete.title}” will be permanently removed. This can’t be undone.`}
          onClose={() => setToDelete(null)}
          onConfirm={async () => {
            await remove(collection, toDelete.id)
            setToDelete(null)
          }}
        />
      )}
    </>
  )
}
