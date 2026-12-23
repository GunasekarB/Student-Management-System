document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'academic-years');
  if (!user) return;
  createCrud({
    title: 'Academic years', subtitle: 'Students are enrolled in an academic year. Only one can be current.', singular: 'Academic year', addLabel: 'Add academic year',
    endpoint: '/api/admin/academic-years',
    columns: [
      { label: 'Name', key: 'name' },
      { label: 'Starts', render: r => fmtDate(r.startDate) },
      { label: 'Ends', render: r => fmtDate(r.endDate) },
      { label: 'Status', render: r => r.current ? '<span class="badge text-bg-success">Current</span>' : '<span class="text-muted">—</span>' }
    ],
    fields: [
      { name: 'name', label: 'Name (for example 2026-2027)', required: true, col: 12 },
      { name: 'startDate', label: 'Start date', type: 'date', required: true },
      { name: 'endDate', label: 'End date', type: 'date', required: true },
      { name: 'current', label: 'Make this the current academic year', type: 'checkbox', col: 12 }
    ]
  });
});
