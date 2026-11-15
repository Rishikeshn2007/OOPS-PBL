import { IconButton } from './Button'

/**
 * columns: [{ key, label, render?(row) }]
 * On narrow screens each row becomes a stacked card (CSS uses data-label).
 */
export default function DataTable({ columns, rows, onEdit, onDelete, rowLabel = (r) => r.name || r.title }) {
  return (
    <div className="table-wrap">
      <table className="table">
        <thead>
          <tr>
            {columns.map((c) => (
              <th key={c.key} scope="col">
                {c.label}
              </th>
            ))}
            <th scope="col" className="th-actions">
              <span className="sr-only">Actions</span>
            </th>
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id}>
              {columns.map((c) => (
                <td key={c.key} data-label={c.label}>
                  {c.render ? c.render(row) : row[c.key]}
                </td>
              ))}
              <td className="cell-actions">
                <div className="row-actions">
                  {onEdit && <IconButton icon="edit" label={`Edit ${rowLabel(row)}`} onClick={() => onEdit(row)} />}
                  {onDelete && <IconButton icon="trash" label={`Delete ${rowLabel(row)}`} onClick={() => onDelete(row)} />}
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
