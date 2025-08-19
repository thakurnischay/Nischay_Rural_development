import { FormEvent, useState } from 'react'
import axios from 'axios'
import { useNavigate } from 'react-router-dom'

export default function Register() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '', role: 'CLIENT' })
  const [error, setError] = useState<string | null>(null)
  const [ok, setOk] = useState<string | null>(null)

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null); setOk(null)
    try {
      await axios.post('/api/auth/register', form)
      setOk('Registered successfully. Please login.')
      setTimeout(() => navigate('/login'), 800)
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Registration failed')
    }
  }

  return (
    <div className="max-w-md mx-auto px-4 py-12">
      <h2 className="text-2xl font-semibold mb-6">Create account</h2>
      <form onSubmit={onSubmit} className="space-y-4">
        <input className="w-full border rounded px-3 py-2" placeholder="Full name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} />
        <input className="w-full border rounded px-3 py-2" placeholder="Email" type="email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} />
        <input className="w-full border rounded px-3 py-2" placeholder="Phone" value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })} />
        <input className="w-full border rounded px-3 py-2" placeholder="Password" type="password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} />
        <select className="w-full border rounded px-3 py-2" value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}>
          <option value="CLIENT">Client</option>
          <option value="WORKER">Worker</option>
        </select>
        {error && <div className="text-sm text-red-600">{error}</div>}
        {ok && <div className="text-sm text-green-600">{ok}</div>}
        <button className="w-full bg-blue-600 text-white rounded px-3 py-2">Register</button>
      </form>
    </div>
  )
}


