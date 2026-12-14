import { render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { VisitorQrPage } from './VisitorQrPage'

describe('VisitorQrPage', () => {
  it('labels anonymous results without claiming unique visitors or footfall', () => {
    render(<VisitorQrPage records={[{ publicId:'qr-1',eventName:'Dean List',opensAt:'2027-02-01T08:00:00Z',closesAt:'2027-02-01T12:00:00Z',status:'OPEN',submissionCount:14,label:'Visitor QR check-in submissions' }]} onCreate={vi.fn()} />)
    expect(screen.getByText('Visitor QR check-in submissions')).toBeInTheDocument()
    expect(screen.getByText('14')).toBeInTheDocument()
    expect(screen.queryByText(/^unique visitors$/i)).not.toBeInTheDocument()
  })
})
