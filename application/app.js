const byId = id => document.getElementById(id);
const storageKey = 'employee-directory';
const fields = ['name', 'email', 'department'];
let employees = JSON.parse(localStorage.getItem(storageKey) ?? '[]');
let editingId = null;

function showDirectory(signedIn) {
  byId('login-panel').hidden = signedIn;
  byId('directory').hidden = !signedIn;
  byId('logout').hidden = !signedIn;
  if (signedIn) renderEmployees();
}

byId('login-form').addEventListener('submit', event => {
  event.preventDefault();
  if (byId('username').value !== 'admin' || byId('password').value !== 'admin123') {
    byId('login-error').textContent = 'Invalid username or password.';
    return;
  }
  sessionStorage.setItem('signed-in', 'yes');
  byId('login-error').textContent = '';
  event.currentTarget.reset();
  showDirectory(true);
});

byId('logout').addEventListener('click', () => {
  sessionStorage.removeItem('signed-in');
  resetForm();
  byId('search').value = '';
  byId('status').textContent = '';
  showDirectory(false);
});

function resetForm() {
  editingId = null;
  byId('employee-form').reset();
  byId('form-title').textContent = 'Add employee';
  byId('employee-error').textContent = '';
  byId('cancel').hidden = true;
}

function saveEmployees(nextEmployees, message) {
  localStorage.setItem(storageKey, JSON.stringify(nextEmployees));
  employees = nextEmployees;
  byId('status').textContent = message;
  renderEmployees();
}

byId('employee-form').addEventListener('submit', event => {
  event.preventDefault();
  const [name, email, department] = fields.map(id => byId(id).value.trim());
  const error = byId('employee-error');
  if (!name || !email || !department) {
    error.textContent = 'Name, email and department are required.';
    return;
  }
  if (byId('email').validity.typeMismatch) {
    error.textContent = 'Enter a valid email address.';
    return;
  }
  if (employees.some(item => item.id !== editingId && item.email.toLowerCase() === email.toLowerCase())) {
    error.textContent = 'An employee with this email already exists.';
    return;
  }

  const employee = { id: editingId ?? crypto.randomUUID(), name, email, department };
  const next = editingId
    ? employees.map(item => item.id === editingId ? employee : item)
    : [...employees, employee];
  saveEmployees(next, editingId ? 'Employee updated.' : 'Employee added.');
  resetForm();
});

function editEmployee(employee) {
  editingId = employee.id;
  fields.forEach(id => { byId(id).value = employee[id]; });
  byId('employee-error').textContent = '';
  byId('form-title').textContent = 'Edit employee';
  byId('cancel').hidden = false;
  byId('name').focus();
}

function renderEmployees() {
  const query = byId('search').value.trim().toLowerCase();
  const matches = employees.filter(employee =>
    fields.some(field => employee[field].toLowerCase().includes(query))
  );
  const table = byId('employee-rows');
  table.replaceChildren();
  for (const employee of matches) {
    const row = table.insertRow();
    fields.forEach(field => { row.insertCell().textContent = employee[field]; });
    const actions = row.insertCell();
    addAction(actions, 'Edit', () => editEmployee(employee));
    addAction(actions, 'Delete', () => {
      if (window.confirm('Delete ' + employee.name + '?')) {
        saveEmployees(employees.filter(item => item.id !== employee.id), 'Employee deleted.');
        if (editingId === employee.id) resetForm();
      }
    });
  }
  byId('empty-results').hidden = matches.length > 0;
}

function addAction(cell, label, action) {
  const button = document.createElement('button');
  button.className = 'secondary';
  button.textContent = label;
  button.addEventListener('click', action);
  cell.append(button);
}

byId('cancel').addEventListener('click', resetForm);
byId('search').addEventListener('input', renderEmployees);
showDirectory(sessionStorage.getItem('signed-in') === 'yes');
