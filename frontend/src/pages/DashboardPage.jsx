import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { CheckCircle, Clock, ListTodo, Plus, TrendingUp } from 'lucide-react'
import { taskService } from '../services/taskService'
import useAuthStore from '../store/authStore'

export default function DashboardPage() {
  const { user } = useAuthStore()
  const [summary, setSummary] = useState(null)
  const [recentTasks, setRecentTasks] = useState([])

  useEffect(() => {
    taskService.getSummary().then(r => setSummary(r.data.data)).catch(() => {})
    taskService.getAll({ page: 0, size: 5, sortBy: 'createdAt', direction: 'desc' })
      .then(r => setRecentTasks(r.data.data.content)).catch(() => {})
  }, [])

  const cards = [
    { label: 'Total Tasks', value: summary?.totalTasks ?? '—', icon: <TrendingUp />, color: 'blue' },
    { label: 'To Do', value: summary?.todoTasks ?? '—', icon: <ListTodo />, color: 'yellow' },
    { label: 'In Progress', value: summary?.inProgressTasks ?? '—', icon: <Clock />, color: 'orange' },
    { label: 'Done', value: summary?.doneTasks ?? '—', icon: <CheckCircle />, color: 'green' },
  ]

  const colorMap = {
    blue: 'bg-blue-50 text-blue-600',
    yellow: 'bg-yellow-50 text-yellow-600',
    orange: 'bg-orange-50 text-orange-600',
    green: 'bg-green-50 text-green-600',
  }

  const statusColors = {
    TODO: 'bg-gray-100 text-gray-600',
    IN_PROGRESS: 'bg-blue-100 text-blue-600',
    DONE: 'bg-green-100 text-green-600',
  }

  const priorityColors = {
    LOW: 'text-gray-400',
    MEDIUM: 'text-blue-400',
    HIGH: 'text-orange-400',
    URGENT: 'text-red-500',
  }

  return (
    <div className="p-6 max-w-5xl mx-auto">
      <div className="mb-8">
        <h2 className="text-2xl font-bold text-gray-900">
          Good day, {user?.fullName || user?.username}! 👋
        </h2>
        <p className="text-gray-500 mt-1">Here's your task overview</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
        {cards.map(({ label, value, icon, color }) => (
          <div key={label} className="card">
            <div className={`w-10 h-10 rounded-lg flex items-center justify-center mb-3 ${colorMap[color]}`}>
              {icon}
            </div>
            <p className="text-2xl font-bold text-gray-900">{value}</p>
            <p className="text-sm text-gray-500 mt-1">{label}</p>
          </div>
        ))}
      </div>

      {/* Recent Tasks */}
      <div className="card">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-semibold text-gray-800">Recent Tasks</h3>
          <Link to="/tasks" className="text-sm text-blue-600 hover:underline flex items-center gap-1">
            <Plus size={14} /> Add Task
          </Link>
        </div>

        {recentTasks.length === 0 ? (
          <div className="text-center py-10 text-gray-400">
            <CheckCircle size={40} className="mx-auto mb-3 opacity-30" />
            <p>No tasks yet.</p>
            <Link to="/tasks" className="text-blue-600 text-sm hover:underline mt-1 inline-block">Create your first task →</Link>
          </div>
        ) : (
          <div className="space-y-3">
            {recentTasks.map(task => (
              <div key={task.id} className="flex items-center justify-between p-3 rounded-lg hover:bg-gray-50 border border-gray-100">
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-800 truncate">{task.title}</p>
                  {task.dueDate && (
                    <p className="text-xs text-gray-400 mt-0.5">Due: {task.dueDate}</p>
                  )}
                </div>
                <div className="flex items-center gap-2 ml-3">
                  <span className={`text-xs font-medium ${priorityColors[task.priority]}`}>
                    {task.priority}
                  </span>
                  <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${statusColors[task.status]}`}>
                    {task.status.replace('_', ' ')}
                  </span>
                  {task.aiGenerated && (
                    <span className="text-xs bg-purple-100 text-purple-600 px-2 py-0.5 rounded-full">AI</span>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
