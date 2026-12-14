import {useState} from 'react'
import {render,screen} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe,expect,it,vi} from 'vitest'
import {AccountAdministrationPage} from './AccountAdministrationPage'
import type {ManagedAccount} from './administrationApi'

describe('AccountAdministrationPage',()=>{
  it('creates a role-specific account with a temporary password',async()=>{const create=vi.fn();render(<AccountAdministrationPage accounts={[]} currentAccountId="admin-1" onCreate={create} onDeactivate={vi.fn()}/>);await userEvent.type(screen.getByLabelText('Display name'),'Program Director');await userEvent.type(screen.getByLabelText('Email'),'director@example.test');await userEvent.type(screen.getByLabelText('Temporary password'),'Temporary123!');await userEvent.selectOptions(screen.getByLabelText('Role'),'PROGRAM_DIRECTOR');await userEvent.click(screen.getByRole('button',{name:'Create account'}));expect(create).toHaveBeenCalledWith({displayName:'Program Director',email:'director@example.test',temporaryPassword:'Temporary123!',role:'PROGRAM_DIRECTOR'});expect(screen.getByRole('status')).toHaveTextContent(/must change the temporary password/i)})

  it('deactivates another active account after confirmation while protecting the current administrator',async()=>{
    const admin={publicId:'admin-1',email:'admin@example.test',displayName:'Technical Administrator',status:'ACTIVE' as const,roles:['SYSTEM_ADMIN' as const],forcePasswordChange:false}
    const director={publicId:'director-1',email:'director@example.test',displayName:'Program Director',status:'ACTIVE' as const,roles:['PROGRAM_DIRECTOR' as const],forcePasswordChange:false}
    function Harness(){const[accounts,setAccounts]=useState<ManagedAccount[]>([admin,director]);return <AccountAdministrationPage accounts={accounts} currentAccountId="admin-1" onCreate={vi.fn()} onDeactivate={async id=>setAccounts(current=>current.map(account=>account.publicId===id?{...account,status:'INACTIVE'}:account))}/>}
    render(<Harness/>)
    expect(screen.getAllByRole('button',{name:'Deactivate account'})).toHaveLength(1)
    await userEvent.click(screen.getByRole('button',{name:'Deactivate account'}))
    expect(screen.getByText(/Program Director will no longer be able to sign in/i)).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button',{name:'Confirm deactivation'}))
    expect(screen.queryByRole('button',{name:'Deactivate account'})).not.toBeInTheDocument()
    expect(screen.getByText('INACTIVE')).toBeInTheDocument()
  })
})
