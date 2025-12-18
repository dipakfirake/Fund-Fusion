import React from 'react';
import { Navigate } from 'react-router-dom';

export default function ProtectedRoute({ children, requiredRoles }){
  const token = localStorage.getItem('ff_token');
  if(!token) return <Navigate to="/login" replace />;
  if(requiredRoles && requiredRoles.length>0){
    try{
      const user = JSON.parse(localStorage.getItem('ff_user') || '{}');
      const role = user.role || user.roles || null;
      if(!role) return <Navigate to="/login" replace />;
      const has = Array.isArray(role) ? role.some(r=> requiredRoles.includes(r)) : requiredRoles.includes(role);
      if(!has) return <Navigate to="/" replace />;
    }catch(e){
      return <Navigate to="/login" replace />;
    }
  }
  return children;
}
