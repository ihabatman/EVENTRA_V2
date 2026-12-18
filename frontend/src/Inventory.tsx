import { useEffect, useState, type FormEvent } from 'react'
import { api, ApiError } from './api'
import { QrCode } from './QrCode'
import { Borrowing } from './Borrowing'
import './inventory.css'

export type Equipment = {
  id: number
  name: string
  category: string
  location: string
  description: string
  total: number
  damaged: number
  usable: number
  code: string
  version: number
}
type Catalogue = { canManage: boolean, items: Equipment[] }

export function Inventory() {
  const [data, setData] = useState<Catalogue>()
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)
  const [editing, setEditing] = useState<number>()

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    api<Catalogue>('/inventory', { signal }).then(result => {
      if (!signal.aborted) setData(result)
    }).catch(e => {
      if (!signal.aborted) setError(e instanceof ApiError && e.status === 403
        ? 'You no longer have access to equipment.' : 'Could not load equipment.')
    })
    return () => controller.abort()
  }, [revision])

  function reload() {
    setEditing(undefined)
    setData(undefined)
    setError('')
    setRevision(value => value + 1)
  }

  return <div className="inventory">
    <div className="event-actions">
      <h1>Equipment</h1>
      {data?.canManage && editing === undefined &&
        <button onClick={() => setEditing(0)}>Add equipment</button>}
    </div>
    {data?.canManage && editing === undefined && <Borrowing />}
    {error ? <><p role="alert">{error}</p><button onClick={reload}>Retry</button></>
      : !data ? <p role="status">Loading equipment...</p>
      : editing !== undefined && data.canManage ?
        <EquipmentForm item={data.items.find(item => item.id === editing)}
          cancel={() => setEditing(undefined)} reload={reload} />
      : !data.items.length ? <p>No equipment has been added yet.</p>
      : data.items.map(item => <section key={item.id} className="equipment-row">
          <img src={'/api/inventory/' + item.id + '/image'} loading="lazy" alt={item.name} />
          <div>
            <h2>{item.name}</h2>
            <p>{item.category} / {item.location}</p>
            <p>{item.description}</p>
            <div className="equipment-stock">
              <strong>{item.usable} usable</strong>
              <span>{item.total} total</span>
              <span>{item.damaged} damaged</span>
            </div>
            {data.canManage && <button aria-label={'Edit ' + item.name}
              onClick={() => setEditing(item.id)}>Edit</button>}
          </div>
          <QrCode value={item.code} label={item.name + ' QR code'} />
        </section>)}
  </div>
}

function EquipmentForm({ item, cancel, reload }: { item?: Equipment, cancel: () => void, reload: () => void }) {
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const body = new FormData(event.currentTarget)
    if (item) body.set('version', String(item.version))
    const image = (event.currentTarget.elements.namedItem('image') as HTMLInputElement).files?.[0]
    if (image) {
      if (!image.size || image.size > 5 * 1024 * 1024) return setError('Choose an image up to 5 MiB.')
      body.set('image', image)
    } else {
      if (!item) return setError('Choose a PNG or JPEG image.')
      body.delete('image')
    }
    if (Number(body.get('damaged')) > Number(body.get('total')))
      return setError('Damaged quantity cannot exceed the total.')
    setError('')
    setSaving(true)
    try {
      await api(item ? '/inventory/' + item.id : '/inventory', { method: item ? 'PATCH' : 'POST', body })
      reload()
    } catch (e) {
      setSaving(false)
      setError(e instanceof ApiError && e.status === 403 ? 'Only SRC representatives can save equipment.'
        : e instanceof ApiError && e.status === 409 ? 'This equipment changed. Cancel to reload the catalogue, then reapply your changes.'
        : e instanceof ApiError && e.status === 400 ? 'Check all fields and choose a valid PNG or JPEG up to 25 megapixels.'
        : 'Could not confirm the save. Check the catalogue before trying again.')
    }
  }

  return <section className="event-form">
    <h2>{item ? 'Edit ' + item.name : 'Add equipment'}</h2>
    <form onSubmit={save}>
      <fieldset disabled={saving}>
        <label>Name<input name="name" defaultValue={item?.name} maxLength={160} required autoFocus /></label>
        <div className="event-dates">
          <label>Category<input name="category" defaultValue={item?.category} maxLength={100} required /></label>
          <label>Location<input name="location" defaultValue={item?.location} maxLength={200} required /></label>
        </div>
        <label>Description<textarea name="description" defaultValue={item?.description} maxLength={4000} required /></label>
        <label>Image (PNG or JPEG, up to 5 MiB and 25 megapixels){item && ' - leave blank to keep the current image'}
          <input name="image" type="file" accept="image/png,image/jpeg" required={!item} />
        </label>
        <div className="event-dates">
          <label>Total<input name="total" type="number" min="0" max="2147483647" defaultValue={item?.total} required /></label>
          <label>Damaged<input name="damaged" type="number" min="0" max="2147483647" defaultValue={item?.damaged} required /></label>
        </div>
        {error && <p role="alert">{error}</p>}
        <div className="event-actions">
          <button type="submit">{saving ? 'Saving...' : 'Save equipment'}</button>
          <button type="button" className="secondary" onClick={error ? reload : cancel}>Cancel</button>
        </div>
      </fieldset>
    </form>
  </section>
}
