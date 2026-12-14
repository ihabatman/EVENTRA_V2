import {apiRequest} from '../../app/api/sessionClient'
import type {AccountRole} from '../auth/authApi'
export type ManagedAccount={publicId:string;email:string;displayName:string;status:'ACTIVE'|'INACTIVE';roles:AccountRole[];forcePasswordChange:boolean}
export type CreateManagedAccount={email:string;displayName:string;temporaryPassword:string;role:AccountRole}
export const listAccounts=()=>apiRequest<ManagedAccount[]>('/administration/accounts')
export const createAccount=(input:CreateManagedAccount)=>apiRequest<ManagedAccount>('/administration/accounts',{method:'POST',body:JSON.stringify(input)})
export const deactivateAccount=(accountId:string)=>apiRequest<ManagedAccount>(`/administration/accounts/${accountId}`,{method:'DELETE'})
