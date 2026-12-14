import { FormEvent, useState } from 'react'
import type { AccountRole } from '../auth/authApi'
import type { CreateManagedAccount, ManagedAccount } from './administrationApi'

const roles: AccountRole[] = ['PROGRAM_DIRECTOR', 'HIGH_COMMITTEE', 'DEPARTMENT_LEADER', 'COMMITTEE_MEMBER', 'SYSTEM_ADMIN']

type Props = {
  accounts: ManagedAccount[]
  currentAccountId: string
  onCreate: (input: CreateManagedAccount) => Promise<unknown> | unknown
  onDeactivate: (accountId: string) => Promise<unknown> | unknown
}

export function AccountAdministrationPage({ accounts, currentAccountId, onCreate, onDeactivate }: Props) {
  const [sent, setSent] = useState(false)
  const [pendingDeactivation, setPendingDeactivation] = useState<ManagedAccount | null>(null)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const formElement = event.currentTarget
    const form = new FormData(formElement)
    await onCreate({
      displayName: String(form.get('displayName')),
      email: String(form.get('email')),
      temporaryPassword: String(form.get('temporaryPassword')),
      role: String(form.get('role')) as AccountRole,
    })
    setSent(true)
    formElement.reset()
  }

  async function confirmDeactivation() {
    if (!pendingDeactivation) return
    await onDeactivate(pendingDeactivation.publicId)
    setPendingDeactivation(null)
  }

  return <div className="stack">
    <section className="panel form-panel">
      <span className="eyebrow">System Administrator</span>
      <h2>Create operational account</h2>
      <p className="boundary-note">The new user must change the temporary password before operational use. Share it through an approved private channel.</p>
      <form className="form-grid" onSubmit={submit}>
        <div><label htmlFor="account-name">Display name</label><input id="account-name" name="displayName" required maxLength={120}/></div>
        <div><label htmlFor="account-email">Email</label><input id="account-email" name="email" type="email" required/></div>
        <div><label htmlFor="account-password">Temporary password</label><input id="account-password" name="temporaryPassword" type="password" minLength={12} required autoComplete="new-password"/></div>
        <div><label htmlFor="account-role">Role</label><select id="account-role" name="role" defaultValue="PROGRAM_DIRECTOR">{roles.map(role=><option value={role} key={role}>{role.replaceAll('_',' ')}</option>)}</select></div>
        {sent&&<div className="success-note full-field" role="status">Account created. The user must change the temporary password before operational use.</div>}
        <button className="primary-button fit-button" type="submit">Create account</button>
      </form>
    </section>

    <section>
      <div className="section-heading"><div><span className="eyebrow">Access control</span><h2>Accounts</h2></div></div>
      <p className="muted">Deactivation blocks future login while preserving event assignments and audit history.</p>
      {pendingDeactivation && <div className="panel confirmation-panel" role="alertdialog" aria-labelledby="deactivation-title">
        <h3 id="deactivation-title">Deactivate {pendingDeactivation.displayName}?</h3>
        <p>{pendingDeactivation.displayName} will no longer be able to sign in. Existing operational records will remain available.</p>
        <div className="form-actions">
          <button className="secondary-button" type="button" onClick={() => void confirmDeactivation()}>Confirm deactivation</button>
          <button className="text-button" type="button" onClick={() => setPendingDeactivation(null)}>Cancel</button>
        </div>
      </div>}
      <div className="card-grid">{accounts.map(account=><article className="panel account-card" key={account.publicId}>
        <span className="eyebrow">{account.status}</span>
        <h3>{account.displayName}</h3>
        <p>{account.email}</p>
        <p className="muted">{account.roles.map(role=>role.replaceAll('_',' ')).join(', ')}</p>
        <code>{account.publicId}</code>
        {account.status==='ACTIVE' && account.publicId!==currentAccountId && <button className="secondary-button" type="button" onClick={()=>setPendingDeactivation(account)}>Deactivate account</button>}
        {account.publicId===currentAccountId && <p className="muted account-note">Current account</p>}
      </article>)}</div>
    </section>
  </div>
}
