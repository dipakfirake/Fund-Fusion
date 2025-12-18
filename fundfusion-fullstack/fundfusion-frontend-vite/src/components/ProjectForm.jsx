import React, {useState, useEffect} from 'react';
import { Form, Button, Alert, Row, Col } from 'react-bootstrap';
import { createProject, updateProject, getProject } from '../services/projectService';
import { useNavigate, useParams } from 'react-router-dom';

const numRegex = /^\d+(\.\d{1,2})?$/;

export default function ProjectForm(){
  const { id } = useParams();
  const isEdit = Boolean(id);
  const [title,setTitle]=useState('');
  const [description,setDescription]=useState('');
  const [targetAmount,setTargetAmount]=useState('');
  const [isInvestment,setIsInvestment]=useState(false);
  const [profitPercentage,setProfitPercentage]=useState('');
  const [totalShares,setTotalShares]=useState('');
  const [sharePrice,setSharePrice]=useState('');
  const [error,setError]=useState('');
  const navigate = useNavigate();

  useEffect(()=>{
    if(isEdit){
      getProject(id).then(p=>{
        setTitle(p.title||'');
        setDescription(p.description||'');
        setTargetAmount(p.targetAmount||'');
        setIsInvestment(Boolean(p.isInvestmentOpportunity));
        setProfitPercentage(p.profitPercentagePerAnnum!=null?String(p.profitPercentagePerAnnum):'');
        setTotalShares(p.totalShares!=null?String(p.totalShares):'');
        setSharePrice(p.sharePrice!=null?String(p.sharePrice):'');
      }).catch(()=>setError('Failed to load project'));
    }
  },[id]);

  async function submit(e){
    e.preventDefault();
    setError('');
    if(!title) return setError('Title required');
    if(!description) return setError('Description required');
    if(!targetAmount || !numRegex.test(String(targetAmount))) return setError('Target amount must be a valid number');

    if(isInvestment){
      if(!profitPercentage || !numRegex.test(String(profitPercentage))) return setError('ROI must be a valid number');
      if(!totalShares || !/^\d+$/.test(String(totalShares))) return setError('Total shares must be a valid integer');
      if(!sharePrice || !numRegex.test(String(sharePrice))) return setError('Share price must be a valid number');
    }

    try{
      const payload = {
        title,
        description,
        targetAmount: parseFloat(targetAmount),
        isInvestmentOpportunity: isInvestment,
      };

      if(isInvestment){
        payload.profitPercentagePerAnnum = parseFloat(profitPercentage);
        payload.totalShares = parseInt(totalShares,10);
        payload.sharePrice = parseFloat(sharePrice);
      }

      if(isEdit){
        await updateProject(id,payload);
      }else{
        await createProject(payload);
      }
      navigate('/?refresh=' + Date.now());
    }catch(err){
      setError(err.response?.data?.message || err.message || 'Save failed');
    }
  }

  return (
    <Form onSubmit={submit} style={{maxWidth:720,margin:'0 auto'}}>
      <h3 className="mb-3">{isEdit? 'Edit' : 'Create'} Project</h3>
      {error && <Alert variant="danger">{error}</Alert>}
      <Form.Group className="mb-2">
        <Form.Label>Title</Form.Label>
        <Form.Control value={title} onChange={e=>setTitle(e.target.value)} required />
      </Form.Group>
      <Form.Group className="mb-2">
        <Form.Label>Description</Form.Label>
        <Form.Control as="textarea" rows={4} value={description} onChange={e=>setDescription(e.target.value)} required />
      </Form.Group>
      <Form.Group className="mb-3">
        <Form.Label>Target Amount (₹)</Form.Label>
        <Form.Control value={targetAmount} onChange={e=>setTargetAmount(e.target.value)} required />
      </Form.Group>

      <Form.Group className="mb-3">
        <Form.Check type="checkbox" label="Mark as Investment Opportunity" checked={isInvestment} onChange={e=>setIsInvestment(e.target.checked)} />
      </Form.Group>

      {isInvestment && (
        <>
          <Row className="g-2">
            <Col md={4}>
              <Form.Group className="mb-2">
                <Form.Label>ROI (% p.a.)</Form.Label>
                <Form.Control value={profitPercentage} onChange={e=>setProfitPercentage(e.target.value)} required />
              </Form.Group>
            </Col>
            <Col md={4}>
              <Form.Group className="mb-2">
                <Form.Label>Total Shares</Form.Label>
                <Form.Control value={totalShares} onChange={e=>setTotalShares(e.target.value)} required />
              </Form.Group>
            </Col>
            <Col md={4}>
              <Form.Group className="mb-2">
                <Form.Label>Share Price (₹)</Form.Label>
                <Form.Control value={sharePrice} onChange={e=>setSharePrice(e.target.value)} required />
              </Form.Group>
            </Col>
          </Row>
        </>
      )}

      <Button type="submit">Save</Button>
    </Form>
  );
}
