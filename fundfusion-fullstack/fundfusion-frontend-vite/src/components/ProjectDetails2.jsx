import React, {useEffect, useState} from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getProject, deleteProject } from '../services/projectService';
import { Card, Button, Alert, Modal } from 'react-bootstrap';
import { getCurrentUser } from '../services/authService';
import PageBackButton from './PageBackButton.jsx';

export default function ProjectDetails(){
  const { id } = useParams();
  const [project,setProject]=useState(null);
  const [loading,setLoading]=useState(true);
  const [error,setError]=useState('');
  const [showConfirm,setShowConfirm]=useState(false);
  const navigate = useNavigate();

  useEffect(()=>{
    setLoading(true);
    setError('');
    getProject(id).then(p=>{ setProject(p); setLoading(false); }).catch(err=>{
      setError(err.response?.status===404 ? 'Project not found' : (err.response?.data||'Failed to load'));
      setLoading(false);
    });
  },[id]);

  if(loading) return <p>Loading...</p>;
  if(error) return <Alert variant="warning">{error}</Alert>;

  const user = getCurrentUser();
  const isAdmin = user?.roles?.includes('ROLE_ADMIN');
  const isOwner = project?.owner?.id && user?.id && project.owner.id === user.id;

  async function doDelete(){
    try{
      await deleteProject(id);
      navigate('/');
    }catch(err){
      setError('Delete failed');
    }
  }

  return (
    <>
      <PageBackButton className="mb-3" />
      <Card style={{maxWidth:800, margin:'0 auto'}}>
        <Card.Body>
          <Card.Title>{project.title}</Card.Title>
          <Card.Text>{project.description}</Card.Text>
          <div className="d-flex gap-2">
            {(isAdmin || isOwner) && (
              <>
                <Button variant="primary" onClick={()=>navigate(`/projects/${id}/edit`)}>Edit</Button>
                <Button variant="danger" onClick={()=>setShowConfirm(true)}>Delete</Button>
              </>
            )}
          </div>
        </Card.Body>
      </Card>

      <Modal show={showConfirm} onHide={()=>setShowConfirm(false)}>
        <Modal.Header closeButton><Modal.Title>Confirm delete</Modal.Title></Modal.Header>
        <Modal.Body>Are you sure you want to delete this project?</Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={()=>setShowConfirm(false)}>Cancel</Button>
          <Button variant="danger" onClick={doDelete}>Delete</Button>
        </Modal.Footer>
      </Modal>
    </>
  );
}
