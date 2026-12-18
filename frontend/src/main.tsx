import { createRoot } from 'react-dom/client'
import { App } from './App'
import './styles.css'
import { VisitorPage } from './VisitorPage'

const root = createRoot(document.getElementById('root')!)
if (location.pathname === '/visitor') {
  function renderVisitor() {
    const code = location.hash.slice(1)
    root.render(<VisitorPage key={code} code={code} />)
  }
  window.addEventListener('hashchange', renderVisitor)
  renderVisitor()
} else root.render(<App />)
