document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'students');
  if (!user) return;
  createCrud({
    title: 'Students', subtitle: 'Creating a student also creates their login account.', singular: 'Student', addLabel: 'Add student',
    endpoint: '/api/admin/students',
    columns: [
      { label: 'Admission no.', key: 'admissionNumber' },
      { label: 'Name', render: r => esc(r.firstName + ' ' + r.lastName) },
      { label: 'Username', key: 'username' },
      { label: 'Class', render: r => esc(r.className + ' – ' + r.sectionName) },
      { label: 'Academic year', key: 'academicYearName' },
      { label: 'Email', key: 'email' }
    ],
    fields: [
      { name: 'username', label: 'Username', requiredOnCreate: true },
      { name: 'password', label: 'Password (min 6 characters)', type: 'password', requiredOnCreate: true },
      { name: 'admissionNumber', label: 'Admission number', required: true },
      { name: 'dateOfBirth', label: 'Date of birth', type: 'date' },
      { name: 'firstName', label: 'First name', required: true },
      { name: 'lastName', label: 'Last name', required: true },
      { name: 'email', label: 'Email', type: 'email' },
      { name: 'phone', label: 'Phone' },
      { name: 'sectionId', label: 'Class and section', type: 'select', required: true, optionsEndpoint: '/api/admin/sections', optionLabel: o => o.className + ' – ' + o.name },
      { name: 'academicYearId', label: 'Academic year', type: 'select', required: true, optionsEndpoint: '/api/admin/academic-years', optionLabel: o => o.name + (o.current ? ' (current)' : '') }
    ]
  });
});
