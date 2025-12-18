import React, { useState } from 'react';
import { Form, Button, Alert } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { register } from '../services/authService';

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z0-9]).{6,}$/;

export default function Register(){
  const [name,setName]=useState('');
  const [email,setEmail]=useState('');
  const [password,setPassword]=useState('');
  const [error,setError]=useState('');
  const [success,setSuccess]=useState('');
  const navigate = useNavigate();
  const [touched,setTouched] = useState({});

  const nameValid = name.trim().length>0;
  const emailValid = emailRegex.test(email);
  const passwordValid = passwordRegex.test(password);
  const formValid = nameValid && emailValid && passwordValid;

  async function submit(e){
    e.preventDefault();
    setError('');
    setSuccess('');
    setTouched({ name:true, email:true, password:true });
    if(!formValid) return setError('Please fix validation errors');
    try{
      await register(name,email,password);
      setSuccess('Registration successful. You can now login.');
      setTimeout(()=>navigate('/login'),1200);
    }catch(err){
      setError(err.response?.data?.message || 'Registration failed');
    }
  }

  return (
    <Form onSubmit={submit} style={{maxWidth:520,margin:'0 auto'}}>
      <h3 className="mb-3">Register</h3>
      {error && <Alert variant="danger">{error}</Alert>}
      {success && <Alert variant="success">{success}</Alert>}
      <Form.Group className="mb-2" controlId="name">
        <Form.Label>Full name</Form.Label>
        <Form.Control
          type="text"
          value={name}
          onChange={e=>setName(e.target.value)}
          onBlur={()=>setTouched(t=>({...t, name:true}))}
          isInvalid={touched.name && !nameValid}
          required
        />
        <Form.Control.Feedback type="invalid">Name is required</Form.Control.Feedback>
      </Form.Group>
      <Form.Group className="mb-2" controlId="email">
        <Form.Label>Email</Form.Label>
        <Form.Control
          type="email"
          value={email}
          onChange={e=>setEmail(e.target.value)}
          onBlur={()=>setTouched(t=>({...t, email:true}))}
          isInvalid={touched.email && !emailValid}
          required
        />
        <Form.Control.Feedback type="invalid">Enter a valid email address</Form.Control.Feedback>
      </Form.Group>
      <Form.Group className="mb-3" controlId="password">
        <Form.Label>Password</Form.Label>
        <Form.Control
          type="password"
          value={password}
          onChange={e=>setPassword(e.target.value)}
          onBlur={()=>setTouched(t=>({...t, password:true}))}
          isInvalid={touched.password && !passwordValid}
          required
        />
        <Form.Text className="text-muted">Min 6 chars, letters, numbers and at least one symbol.</Form.Text>
        <Form.Control.Feedback type="invalid">Password must include letters, numbers and at least one symbol</Form.Control.Feedback>
      </Form.Group>
      <Button type="submit" disabled={!formValid}>Create account</Button>
    </Form>
  );
}
