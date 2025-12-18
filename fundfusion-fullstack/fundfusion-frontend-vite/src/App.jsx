import React from 'react';
import { BrowserRouter, Routes, Route, Link, useNavigate } from 'react-router-dom';
import { Container, Navbar, Nav, Button } from 'react-bootstrap';
import Home from './pages/Home.jsx';
import Login from './components/Login.jsx';
import Register from './components/Register.jsx';
import ProjectForm from './components/ProjectForm.jsx';
import ProjectDetails from './components/ProjectDetails2.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import AdminDashboard from './pages/AdminDashboard.jsx';
import UserDashboard from './pages/UserDashboard.jsx';
import { logout, getCurrentUser } from './services/authService';

function AppShell(){
  const navigate = useNavigate();
  const user = getCurrentUser();
  function doLogout(){ logout(); navigate('/login'); }

  return (
    <>
      <Navbar bg="dark" variant="dark" expand="lg" sticky="top">
        <Container>
          <Navbar.Brand as={Link} to="/" className="fw-bold">FundFusion</Navbar.Brand>
          <Navbar.Toggle aria-controls="basic-navbar-nav" />
          <Navbar.Collapse id="basic-navbar-nav">
            <Nav className="ms-auto">
              {user ? (
                <>
                  <Navbar.Text className="me-3 text-light">{user.name || user.email}</Navbar.Text>
                  <Button as={Link} to="/dashboard" variant="outline-info" size="sm" className="me-2">💼 Dashboard</Button>
                  {user.roles && user.roles.includes('ROLE_ADMIN') && (
                    <Button as={Link} to="/admin" variant="outline-warning" size="sm" className="me-2">⚙️ Admin</Button>
                  )}
                  <Button variant="outline-danger" size="sm" onClick={doLogout}>Logout</Button>
                </>
              ) : (
                <>
                  <Button as={Link} to="/login" variant="outline-light" size="sm" className="me-2">Login</Button>
                  <Button as={Link} to="/register" variant="light" size="sm">Register</Button>
                </>
              )}
            </Nav>
          </Navbar.Collapse>
        </Container>
      </Navbar>

      <Container className="container-app mt-4">
        <Routes>
          <Route path="/" element={<Home/>} />
          <Route path="/dashboard" element={<ProtectedRoute><UserDashboard/></ProtectedRoute>} />
          <Route path="/admin" element={<ProtectedRoute><AdminDashboard/></ProtectedRoute>} />
          <Route path="/login" element={<Login/>} />
          <Route path="/register" element={<Register/>} />
          <Route path="/projects/new" element={<ProtectedRoute><ProjectForm/></ProtectedRoute>} />
          <Route path="/projects/:id/edit" element={<ProtectedRoute><ProjectForm/></ProtectedRoute>} />
          <Route path="/projects/:id" element={<ProjectDetails/>} />
        </Routes>
      </Container>
    </>
  );
}

export default function App(){
  return (
    <BrowserRouter>
      <AppShell />
    </BrowserRouter>
  );
}
