import { useEffect, useState } from 'react'
import axios from 'axios'

type Category = { id: number; name: string }
type Job = { id: number; title: string; status: string; budget?: number }

export default function ClientDashboard() {
  const [categories, setCategories] = useState<Category[]>([])
  const [jobs, setJobs] = useState<Job[]>([])
  const [form, setForm] = useState({ title: '', description: '', categoryId: '', budget: '', address: '' })
  const token = localStorage.getItem('token')

  useEffect(() => {
    axios.get('/api/categories').then(r => setCategories(r.data))
    if (token) axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
    axios.get('/api/jobs').then(r => setJobs(r.data)).catch(()=>{})
  }, [])

  const postJob = async () => {
    try {
      const payload = {
        title: form.title,
        description: form.description,
        categoryId: form.categoryId ? Number(form.categoryId) : undefined,
        budget: form.budget ? Number(form.budget) : undefined,
        address: form.address
      }
      const res = await axios.post('/api/jobs', payload)
      setJobs([res.data, ...jobs])
      setForm({ title: '', description: '', categoryId: '', budget: '', address: '' })
    } catch (e: any) {
      alert(e?.response?.data || 'Failed to post job. Make sure you are logged in.')
    }
  }

  return (
    <div className="max-w-6xl mx-auto px-4 py-8 grid md:grid-cols-2 gap-8">
      <div>
        <h2 className="text-xl font-semibold mb-4">Post a Job</h2>
        <div className="space-y-3 bg-white border rounded p-4">
          <input className="w-full border rounded px-3 py-2" placeholder="Title" value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} />
          <textarea className="w-full border rounded px-3 py-2" placeholder="Description" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
          <select className="w-full border rounded px-3 py-2" value={form.categoryId} onChange={e => setForm({ ...form, categoryId: e.target.value })}>
            <option value="">Select category</option>
            {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <input className="w-full border rounded px-3 py-2" placeholder="Budget (optional)" value={form.budget} onChange={e => setForm({ ...form, budget: e.target.value })} />
          <input className="w-full border rounded px-3 py-2" placeholder="Address/Location" value={form.address} onChange={e => setForm({ ...form, address: e.target.value })} />
          <button className="w-full bg-blue-600 text-white rounded px-3 py-2" onClick={postJob}>Submit</button>
        </div>
      </div>

      <div>
        <h2 className="text-xl font-semibold mb-4">My Jobs</h2>
        <div className="space-y-3">
          {jobs.map(j => (
            <div key={j.id} className="bg-white border rounded p-4 flex items-center justify-between">
              <div>
                <div className="font-medium">{j.title}</div>
                <div className="text-sm text-gray-600">Status: <span className="uppercase font-semibold">{j.status}</span></div>
              </div>
              {j.budget != null && <div className="text-sm">₹ {j.budget}</div>}
            </div>
          ))}
          {jobs.length === 0 && <div className="text-sm text-gray-600">No jobs yet.</div>}
        </div>
      </div>
    </div>
  )
}


