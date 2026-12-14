import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../auth/authContextValue'
import { AccountAdministrationPage } from './AccountAdministrationPage'
import { createAccount, deactivateAccount, listAccounts, type CreateManagedAccount } from './administrationApi'

export function AdministrationWorkspace() {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const accounts = useQuery({ queryKey: ['accounts'], queryFn: listAccounts })
  const create = useMutation({ mutationFn: createAccount })
  const deactivate = useMutation({ mutationFn: deactivateAccount })

  if (accounts.isPending) return <p role="status">Loading accounts…</p>
  if (accounts.isError || !user) return <div role="alert" className="form-alert">Account administration is available only to a System Administrator.</div>

  const refresh = () => queryClient.invalidateQueries({ queryKey: ['accounts'] })
  return <>
    <div className="page-heading"><div><span className="eyebrow">Access foundation</span><h1>Account administration</h1></div></div>
    <AccountAdministrationPage
      accounts={accounts.data??[]}
      currentAccountId={user.publicId}
      onCreate={async(input:CreateManagedAccount)=>{await create.mutateAsync(input);await refresh()}}
      onDeactivate={async accountId=>{await deactivate.mutateAsync(accountId);await refresh()}}
    />
  </>
}
