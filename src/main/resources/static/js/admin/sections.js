document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'sections');
  if (!user) return;
  createCrud({
    title: 'Sections', subtitle: 'Each class is split into sections such as A and B.', singular: 'Section', addLabel: 'Add section',
    endpoint: '/api/admin/sections',
    columns: [{ label: 'Class', key: 'className' }, { label: 'Section', key: 'name' }],
    fields: [
      { name: 'classId', label: 'Class', type: 'select', required: true, optionsEndpoint: '/api/admin/classes', optionLabel: o => o.name },
      { name: 'name', label: 'Section name', required: true }
    ]
  });
});
