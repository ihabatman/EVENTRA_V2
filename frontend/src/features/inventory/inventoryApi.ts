import{apiRequest}from'../../app/api/sessionClient'
export type InventoryItem={publicId:string;ownerName:string;itemName:string;quantityAvailable:number;qrReference:string|null;active:boolean}
export type BorrowRequest={publicId:string;departmentId:string;departmentName:string;itemId:string;itemName:string;quantity:number;purpose:string;requesterId:string;requesterName:string;status:'PENDING'|'APPROVED'|'REJECTED'}
export type BorrowRequestInput={departmentId:string;itemId:string;quantity:number;purpose:string}
export type CreateInventoryItem={ownerName:string;itemName:string;quantityAvailable:number;qrReference:string}
export const createItem=(input:CreateInventoryItem)=>apiRequest<InventoryItem>('/inventory/items',{method:'POST',body:JSON.stringify(input)})
export const listItems=(eventId:string)=>apiRequest<InventoryItem[]>(`/events/${eventId}/inventory/items`)
export const listRequests=(eventId:string)=>apiRequest<BorrowRequest[]>(`/events/${eventId}/borrow-requests`)
export const submitRequest=(eventId:string,input:BorrowRequestInput)=>apiRequest<BorrowRequest>(`/events/${eventId}/borrow-requests`,{method:'POST',body:JSON.stringify(input)})
export const decide=(eventId:string,requestId:string,decision:'APPROVED'|'REJECTED',reason:string)=>apiRequest<BorrowRequest>(`/events/${eventId}/borrow-requests/${requestId}/decisions`,{method:'POST',body:JSON.stringify({decision,reason})})
