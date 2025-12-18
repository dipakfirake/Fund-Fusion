import React, { useState } from 'react';
import { Form, Button, Alert } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { login } from '../services/authService';

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z0-9]).{6,}$/;

export default function Login(){
  const [email,setEmail]=useState('');
  const [password,setPassword]=useState('');
  const [error,setError]=useState('');
  const [loading,setLoading]=useState(false);
  const [touched, setTouched] = useState({});
  const navigate = useNavigate();

  const emailValid = emailRegex.test(email);
  const passwordValid = passwordRegex.test(password);
  const formValid = emailValid && passwordValid;

  async function submit(e){
    e.preventDefault();
    setError('');
    setTouched({ email: true, password: true });
    if(!formValid) return setError('Please fix validation errors');
    setLoading(true);
    try{
      await login(email,password);
      navigate('/');
    }catch(err){
      setError(err.response?.data || err.message || 'Login failed');
    }finally{setLoading(false)}
  }

  return (
    <Form onSubmit={submit} style={{maxWidth:420,margin:'0 auto'}} noValidate>
      <h3 className="mb-3">Login</h3>
      {error && <Alert variant="danger">{error}</Alert>}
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
      <Button type="submit" disabled={loading || !formValid}>{loading? 'Signing in...' : 'Sign in'}</Button>
    </Form>
  );
}
