import React, { useEffect, useState } from 'react';
import { Tabs, Tab, Table, Button, Badge, Modal, Form } from 'react-bootstrap';
import api from '../services/api';
import investmentService from '../services/investmentService';
import PageBackButton from '../components/PageBackButton';

function UsersTab(){
  const [users, setUsers] = useState([]);
  const [editing, setEditing] = useState(null);
  const [showConfirm, setShowConfirm] = useState(false);
  const [toDelete, setToDelete] = useState(null);

  useEffect(()=>{ load(); }, []);
  function load(){ api.get('/admin/users').then(r=>setUsers(r.data)).catch(()=>{}); }

  function startEdit(u){ setEditing({ ...u, roles: u.roles }); }
  function saveEdit(){
    const payload = { name: editing.name, email: editing.email, roles: editing.roles };
    api.put(`/admin/users/${editing.id}`, payload).then(()=>{ setEditing(null); load(); });
  }

  function confirmDelete(u){ setToDelete(u); setShowConfirm(true); }
  function doDelete(){ api.delete(`/admin/users/${toDelete.id}`).then(()=>{ setShowConfirm(false); setToDelete(null); load(); }); }

  return (
    <div>
      <Table striped bordered hover size="sm">
        <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Roles</th><th>Actions</th></tr></thead>
        <tbody>
          {users.map(u=> (
            <tr key={u.id}>
              <td>{u.id}</td>
              <td>{u.name}</td>
              <td>{u.email}</td>
              <td>{u.roles.map(r => <Badge bg="secondary" className="me-1" key={r}>{r}</Badge>)}</td>
              <td>
                <Button size="sm" className="me-1" onClick={()=>startEdit(u)}>Edit</Button>
                <Button size="sm" variant="danger" onClick={()=>confirmDelete(u)}>Delete</Button>
              </td>
            </tr>
          ))}
        </tbody>
      </Table>

      <Modal show={editing!=null} onHide={()=>setEditing(null)}>
        <Modal.Header closeButton><Modal.Title>Edit User</Modal.Title></Modal.Header>
        <Modal.Body>
          {editing && (
            <Form>
              <Form.Group className="mb-2">
                <Form.Label>Name</Form.Label>
                <Form.Control value={editing.name||''} onChange={e=>setEditing({...editing, name: e.target.value})} />
              </Form.Group>
              <Form.Group className="mb-2">
                <Form.Label>Email</Form.Label>
                <Form.Control value={editing.email||''} onChange={e=>setEditing({...editing, email: e.target.value})} />
              </Form.Group>
              <Form.Group className="mb-2">
                <Form.Label>Roles (comma separated, e.g. ADMIN,USER or ROLE_ADMIN)</Form.Label>
                <Form.Control value={editing.roles.join(',')} onChange={e=>setEditing({...editing, roles: e.target.value.split(',').map(s=>s.trim())})} />
              </Form.Group>
            </Form>
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={()=>setEditing(null)}>Cancel</Button>
          <Button onClick={saveEdit}>Save</Button>
        </Modal.Footer>
      </Modal>

      <Modal show={showConfirm} onHide={()=>setShowConfirm(false)}>
        <Modal.Header closeButton><Modal.Title>Confirm delete</Modal.Title></Modal.Header>
        <Modal.Body>Delete user {toDelete?.email}? This also removes their projects.</Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={()=>setShowConfirm(false)}>Cancel</Button>
          <Button variant="danger" onClick={doDelete}>Delete</Button>
        </Modal.Footer>
      </Modal>
    </div>
  );
}

function ProjectsTab(){
  const [items, setItems] = useState([]);
  useEffect(()=>{ api.get('/admin/projects').then(r=>setItems(r.data)).catch(()=>{}); }, []);

  return (
    <div>
      <Table striped bordered hover size="sm">
        <thead><tr><th>ID</th><th>Title</th><th>Owner</th><th>Target</th><th>Raised</th><th>Created</th></tr></thead>
        <tbody>
          {items.map(p => (
            <tr key={p.id}>
              <td>{p.id}</td>
              <td>{p.title}</td>
              <td>{p.ownerName || p.ownerEmail || '—'}</td>
              <td>{p.targetAmount}</td>
              <td>{p.raisedAmount}</td>
              <td>{new Date(p.createdAt).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </Table>
    </div>
  );
}

function PlansTab(){
  const [plans, setPlans] = React.useState([]);
  const [showCreate, setShowCreate] = React.useState(false);
  const [form, setForm] = React.useState({ planName:'', description:'', durationYears:1, returnPercentagePerAnnum:10.0, isActive:true });

  React.useEffect(()=>{ load(); }, []);
  function load(){ investmentService.getInvestmentPlans().then(r=>{
    const data = r && r.data ? r.data : r; setPlans(Array.isArray(data)?data:[]);
  }).catch(()=>{}); }

  function save(){
    const token = localStorage.getItem('ff_token');
    investmentService.createInvestmentPlan(form, token).then(()=>{ setShowCreate(false); setForm({ planName:'', description:'', durationYears:1, returnPercentagePerAnnum:10.0, isActive:true }); load(); }).catch(e=>{ alert('Failed to create plan'); });
  }

  return (
    <div>
      <div className="mb-3 d-flex justify-content-between">
        <h5>Investment Plans</h5>
        <Button onClick={()=>setShowCreate(true)}>Create Plan</Button>
      </div>
      <Table striped bordered hover size="sm">
        <thead><tr><th>ID</th><th>Name</th><th>Duration (yrs)</th><th>Return % p.a.</th><th>Active</th></tr></thead>
        <tbody>
          {plans.map(p=> (
            <tr key={p.id}><td>{p.id}</td><td>{p.planName}</td><td>{p.durationYears}</td><td>{p.returnPercentagePerAnnum}</td><td>{p.isActive? 'Yes':'No'}</td></tr>
          ))}
        </tbody>
      </Table>

      <Modal show={showCreate} onHide={()=>setShowCreate(false)}>
        <Modal.Header closeButton><Modal.Title>Create Investment Plan</Modal.Title></Modal.Header>
        <Modal.Body>
          <Form>
            <Form.Group className="mb-2"><Form.Label>Name</Form.Label><Form.Control value={form.planName} onChange={e=>setForm({...form, planName: e.target.value})} /></Form.Group>
            <Form.Group className="mb-2"><Form.Label>Description</Form.Label><Form.Control value={form.description} onChange={e=>setForm({...form, description: e.target.value})} /></Form.Group>
            <Form.Group className="mb-2"><Form.Label>Duration (years)</Form.Label><Form.Control type="number" value={form.durationYears} onChange={e=>setForm({...form, durationYears: Number(e.target.value)})} /></Form.Group>
            <Form.Group className="mb-2"><Form.Label>Return % p.a.</Form.Label><Form.Control type="number" value={form.returnPercentagePerAnnum} onChange={e=>setForm({...form, returnPercentagePerAnnum: Number(e.target.value)})} /></Form.Group>
            <Form.Group className="mb-2"><Form.Check type="checkbox" label="Active" checked={form.isActive} onChange={e=>setForm({...form, isActive: e.target.checked})} /></Form.Group>
          </Form>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={()=>setShowCreate(false)}>Cancel</Button>
          <Button onClick={save}>Create</Button>
        </Modal.Footer>
      </Modal>
    </div>
  );
}

export default function AdminDashboard(){
  return (
    <div>
      <PageBackButton className="mb-2" />
      <h3 className="mb-3">Admin Dashboard</h3>
      <Tabs defaultActiveKey="users" id="admin-tabs">
        <Tab eventKey="users" title="Users"><div className="p-3"><UsersTab/></div></Tab>
        <Tab eventKey="projects" title="Projects"><div className="p-3"><ProjectsTab/></div></Tab>
        <Tab eventKey="plans" title="Investment Plans"><div className="p-3"><PlansTab/></div></Tab>
      </Tabs>
    </div>
  );
}
