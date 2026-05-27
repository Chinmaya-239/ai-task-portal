import { useEffect, useState } from 'react'
import toast from 'react-hot-toast'
import { Plus, Search, Pencil, Trash2, Sparkles, X, Loader2, ChevronLeft, ChevronRight } from 'lucide-react'
import { taskService } from '../services/taskService'

const STATUS_OPTIONS = ['TODO', 'IN_PROGRESS', 'DONE']
const PRIORITY_OPTIONS = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']

const statusColors = {
  TODO: 'bg-gray-100 text-gray-600',
  IN_PROGRESS: 'bg-blue-100 text-blue-600',
  DONE: 'bg-green-100 text-green-600',
}

const priorityColors = {
  LOW: 'bg-slate-100 text-slate-500',
  MEDIUM: 'bg-blue-100 text-blue-600',
  HIGH: 'bg-orange-100 text-orange-600',
  URGENT: 'bg-red-100 text-red-600',
}

function TaskModal({ task, onClose, onSave }) {
  const isEdit = !!task?.id
  const [form, setForm] = useState({
    title: task?.title || '',
    description: task?.description || '',
    priority: task?.priority || 'MEDIUM',
    status: task?.status || 'TODO',
    dueDate: task?.dueDate || '',
    estimatedHours: task?.estimatedHours || '',
  })
  const [loading, setLoading] = useState(false)
  const [aiLoading, setAiLoading] = useState(false)
  const [aiSuggestion, setAiSuggestion] = useState(null)

  const handleAiSuggest = async () => {
    if (!form.title.trim()) { toast.error('Enter a title first'); return }
    setAiLoading(true)
    try {
      const res = await taskService.getAiSuggestion(form.title)
      const suggestion = res.data.data
      setAiSuggestion(suggestion)
      setForm(f => ({
        ...f,
        description: suggestion.description,
        priority: suggestion.priority,
        estimatedHours: suggestion.estimatedHours,
      }))
      toast.success(suggestion.aiPowered ? '✨ AI suggestion applied!' : 'Smart suggestion applied')
    } catch (err) {
      toast.error('AI suggestion failed')
    } finally {
      setAiLoading(false)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!form.title.trim()) { toast.error('Title is required'); return }
    setLoading(true)
    try {
      const payload = {
        ...form,
        estimatedHours: form.estimatedHours ? parseFloat(form.estimatedHours) : null,
        dueDate: form.dueDate || null,
      }
      if (isEdit) {
        await taskService.update(task.id, payload)
        toast.success('Task updated!')
      } else {
        await taskService.create(payload)
        toast.success('Task created!')
      }
      onSave()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Error saving task')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl w-full max-w-lg shadow-2xl">
        <div className="flex items-center justify-between p-6 border-b">
          <h3 className="text-lg font-semibold">{isEdit ? 'Edit Task' : 'New Task'}</h3>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600"><X size={20} /></button>
        </div>

        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Title *</label>
            <div className="flex gap-2">
              <input className="input-field" placeholder="Task title..." required
                value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} />
              {!isEdit && (
                <button type="button" onClick={handleAiSuggest} disabled={aiLoading}
                  className="flex items-center gap-1 px-3 py-2 bg-purple-600 text-white rounded-lg hover:bg-purple-700 text-sm whitespace-nowrap disabled:opacity-50">
                  {aiLoading ? <Loader2 size={14} className="animate-spin" /> : <Sparkles size={14} />}
                  AI
                </button>
              )}
            </div>
          </div>

          {aiSuggestion && (
            <div className="bg-purple-50 border border-purple-200 rounded-lg p-3 text-xs text-purple-700">
              ✨ {aiSuggestion.aiPowered ? 'Powered by Google Gemini AI' : 'Smart rule-based suggestion applied'}
            </div>
          )}

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
            <textarea className="input-field" rows={3} placeholder="Task description..."
              value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Priority</label>
              <select className="input-field" value={form.priority}
                onChange={e => setForm({ ...form, priority: e.target.value })}>
                {PRIORITY_OPTIONS.map(p => <option key={p}>{p}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
              <select className="input-field" value={form.status}
                onChange={e => setForm({ ...form, status: e.target.value })}>
                {STATUS_OPTIONS.map(s => <option key={s}>{s}</option>)}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Due Date</label>
              <input className="input-field" type="date"
                value={form.dueDate} onChange={e => setForm({ ...form, dueDate: e.target.value })} />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Est. Hours</label>
              <input className="input-field" type="number" step="0.5" min="0" placeholder="e.g. 2.5"
                value={form.estimatedHours} onChange={e => setForm({ ...form, estimatedHours: e.target.value })} />
            </div>
          </div>

          <div className="flex gap-3 pt-2">
            <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
            <button type="submit" disabled={loading} className="btn-primary flex-1">
              {loading ? 'Saving...' : isEdit ? 'Update Task' : 'Create Task'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function TasksPage() {
  const [tasks, setTasks] = useState([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [priorityFilter, setPriorityFilter] = useState('')
  const [loading, setLoading] = useState(false)
  const [showModal, setShowModal] = useState(false)
  const [editTask, setEditTask] = useState(null)

  const fetchTasks = async () => {
    setLoading(true)
    try {
      const params = {
        page, size: 10, sortBy: 'createdAt', direction: 'desc',
        ...(search && { search }),
        ...(statusFilter && { status: statusFilter }),
        ...(priorityFilter && { priority: priorityFilter }),
      }
      const res = await taskService.getAll(params)
      const data = res.data.data
      setTasks(data.content)
      setTotalPages(data.totalPages)
      setTotalElements(data.totalElements)
    } catch {
      toast.error('Failed to load tasks')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchTasks() }, [page, statusFilter, priorityFilter])

  const handleSearch = (e) => {
    e.preventDefault()
    setPage(0)
    fetchTasks()
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this task?')) return
    try {
      await taskService.delete(id)
      toast.success('Task deleted')
      fetchTasks()
    } catch { toast.error('Delete failed') }
  }

  const handleStatusChange = async (task, newStatus) => {
    try {
      await taskService.update(task.id, { ...task, status: newStatus })
      fetchTasks()
    } catch { toast.error('Update failed') }
  }

  const openCreate = () => { setEditTask(null); setShowModal(true) }
  const openEdit = (task) => { setEditTask(task); setShowModal(true) }
  const closeModal = () => { setShowModal(false); setEditTask(null) }
  const onSave = () => { closeModal(); fetchTasks() }

  return (
    <div className="p-6 max-w-6xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">My Tasks</h2>
          <p className="text-gray-500 text-sm mt-1">{totalElements} tasks total</p>
        </div>
        <button onClick={openCreate} className="btn-primary flex items-center gap-2">
          <Plus size={16} /> New Task
        </button>
      </div>

      {/* Filters */}
      <div className="flex flex-wrap gap-3 mb-6">
        <form onSubmit={handleSearch} className="flex gap-2 flex-1 min-w-0">
          <div className="relative flex-1">
            <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input className="input-field pl-9" placeholder="Search tasks..."
              value={search} onChange={e => setSearch(e.target.value)} />
          </div>
          <button type="submit" className="btn-secondary">Search</button>
        </form>

        <select className="input-field w-36" value={statusFilter}
          onChange={e => { setStatusFilter(e.target.value); setPage(0) }}>
          <option value="">All Status</option>
          {STATUS_OPTIONS.map(s => <option key={s}>{s}</option>)}
        </select>

        <select className="input-field w-36" value={priorityFilter}
          onChange={e => { setPriorityFilter(e.target.value); setPage(0) }}>
          <option value="">All Priority</option>
          {PRIORITY_OPTIONS.map(p => <option key={p}>{p}</option>)}
        </select>
      </div>

      {/* Task List */}
      {loading ? (
        <div className="text-center py-16 text-gray-400">
          <Loader2 size={32} className="animate-spin mx-auto mb-3" />
          Loading tasks...
        </div>
      ) : tasks.length === 0 ? (
        <div className="card text-center py-16">
          <p className="text-gray-400 text-lg">No tasks found</p>
          <button onClick={openCreate} className="btn-primary mt-4 inline-flex items-center gap-2">
            <Plus size={16} /> Create Task
          </button>
        </div>
      ) : (
        <div className="space-y-2">
          {tasks.map(task => (
            <div key={task.id} className="bg-white border border-gray-100 rounded-xl p-4 hover:shadow-sm transition-shadow">
              <div className="flex items-start gap-4">
                {/* Status toggle */}
                <button
                  onClick={() => handleStatusChange(task, task.status === 'DONE' ? 'IN_PROGRESS' : task.status === 'IN_PROGRESS' ? 'DONE' : 'IN_PROGRESS')}
                  className={`mt-0.5 w-5 h-5 rounded-full border-2 flex-shrink-0 transition-colors ${
                    task.status === 'DONE' ? 'bg-green-500 border-green-500' :
                    task.status === 'IN_PROGRESS' ? 'border-blue-400 bg-blue-100' : 'border-gray-300'
                  }`} />

                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 flex-wrap">
                    <h4 className={`font-medium text-gray-800 ${task.status === 'DONE' ? 'line-through text-gray-400' : ''}`}>
                      {task.title}
                    </h4>
                    {task.aiGenerated && (
                      <span className="text-xs bg-purple-100 text-purple-600 px-2 py-0.5 rounded-full flex items-center gap-1">
                        <Sparkles size={10} /> AI
                      </span>
                    )}
                  </div>
                  {task.description && (
                    <p className="text-sm text-gray-500 mt-1 line-clamp-2">{task.description}</p>
                  )}
                  <div className="flex items-center gap-3 mt-2 flex-wrap">
                    <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${statusColors[task.status]}`}>
                      {task.status.replace('_', ' ')}
                    </span>
                    <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${priorityColors[task.priority]}`}>
                      {task.priority}
                    </span>
                    {task.dueDate && (
                      <span className="text-xs text-gray-400">📅 {task.dueDate}</span>
                    )}
                    {task.estimatedHours && (
                      <span className="text-xs text-gray-400">⏱ {task.estimatedHours}h</span>
                    )}
                    {task.blockchainHash && (
                      <span className="text-xs text-gray-300" title={task.blockchainHash}>
                        🔗 {task.blockchainHash.slice(0, 8)}...
                      </span>
                    )}
                  </div>
                </div>

                <div className="flex items-center gap-1 flex-shrink-0">
                  <button onClick={() => openEdit(task)} className="p-2 text-gray-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors">
                    <Pencil size={15} />
                  </button>
                  <button onClick={() => handleDelete(task.id)} className="p-2 text-gray-400 hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors">
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-3 mt-6">
          <button onClick={() => setPage(p => p - 1)} disabled={page === 0} className="btn-secondary flex items-center gap-1 disabled:opacity-40">
            <ChevronLeft size={16} /> Prev
          </button>
          <span className="text-sm text-gray-600">Page {page + 1} of {totalPages}</span>
          <button onClick={() => setPage(p => p + 1)} disabled={page >= totalPages - 1} className="btn-secondary flex items-center gap-1 disabled:opacity-40">
            Next <ChevronRight size={16} />
          </button>
        </div>
      )}

      {showModal && <TaskModal task={editTask} onClose={closeModal} onSave={onSave} />}
    </div>
  )
}
