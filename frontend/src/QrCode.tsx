import { create } from 'qrcode'

export function QrCode({ value, label }: { value: string, label: string }) {
  const { modules } = create(value)
  const size = modules.size + 8
  let path = ''
  for (let y = 0; y < modules.size; y++)
    for (let x = 0; x < modules.size; x++)
      if (modules.get(y, x)) path += `M${x + 4} ${y + 4}h1v1h-1z`
  return <svg role="img" aria-label={label} viewBox={`0 0 ${size} ${size}`}
    style={{ width: 'min(100%, 16rem)', background: 'white' }} shapeRendering="crispEdges">
    <path d={path} fill="black" />
  </svg>
}
