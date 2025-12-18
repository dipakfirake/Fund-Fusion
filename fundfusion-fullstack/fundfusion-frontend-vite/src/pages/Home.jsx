import React, {useEffect, useState} from 'react';
import { Row, Col, Card, Spinner, Button, Badge } from 'react-bootstrap';
import { listProjects } from '../services/projectService';
import { Link, useSearchParams } from 'react-router-dom';
import { getCurrentUser } from '../services/authService';
import InvestmentModal from '../components/InvestmentModalClean.jsx';

export default function Home(){
  const [projects,setProjects]=useState([]);
  const [loading,setLoading]=useState(true);
  const [searchParams] = useSearchParams();
  const [showInvestModal, setShowInvestModal] = useState(false);
  const [selectedProject, setSelectedProject] = useState(null);

  useEffect(()=>{
    setLoading(true);
    listProjects().then(data=>setProjects(data)).catch(()=>{}).finally(()=>setLoading(false));
  },[searchParams]);

  const user = getCurrentUser();
  const isAdmin = user && ( (user.roles && (user.roles.includes('ADMIN') || user.roles.includes('ROLE_ADMIN'))) || (user.authorities && user.authorities.includes('ROLE_ADMIN')) );

  const handleInvestClick = (project) => {
    setSelectedProject(project);
    setShowInvestModal(true);
  };

  const handleInvestSuccess = () => {
    listProjects().then(data=>setProjects(data)).catch(()=>{});
  };

  return (
    <>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <div>
          <h1>🚀 FundFusion - Investment Opportunities</h1>
          <p className="text-muted">Browse investment opportunities and grow your wealth.</p>
        </div>
        <div>
          {user ? (
            <>
              <Button as={Link} to="/dashboard" className="me-2" variant="info">📊 Dashboard</Button>
              {isAdmin && <Button as={Link} to="/projects/new">Create Project</Button>}
            </>
          ) : (
            <Button as={Link} to="/login">Login to Invest</Button>
          )}
        </div>
      </div>

      {loading ? (
        <div className="text-center"><Spinner animation="border" /></div>
      ) : projects.length === 0 ? (
        <p>No projects found.</p>
      ) : (
        <Row xs={1} md={2} lg={3} className="g-4">
          {projects.filter(p => p.isInvestmentOpportunity).map(p => (
            <Col key={p.id}>
              <Card className="h-100 shadow-sm">
                <Card.Body>
                  <div className="d-flex justify-content-between align-items-start mb-2">
                    <Card.Title className="card-title">{p.title}</Card.Title>
                    {p.isInvestmentOpportunity && (
                      <Badge bg="success">Investment</Badge>
                    )}
                  </div>
                  <Card.Text>{p.description}</Card.Text>
                  {p.isInvestmentOpportunity && (
                    <div className="mb-3 p-2 bg-light rounded">
                      <small className="d-block"><strong>ROI: {p.profitPercentagePerAnnum}% p.a.</strong></small>
                      <small className="text-muted d-block">Raised: ₹{p.raisedAmount?.toFixed(0)} / ₹{p.targetAmount?.toFixed(0)}</small>
                      <small className="text-muted d-block">Shares: {p.soldShares} / {p.totalShares} @ ₹{p.sharePrice}/share</small>
                    </div>
                  )}

                  <div className="d-flex justify-content-between gap-2">
                    <Button as={Link} to={`/projects/${p.id}`} variant="outline-primary" size="sm" className="flex-grow-1">
                      View Details
                    </Button>
                    {p.isInvestmentOpportunity && user && (
                      <Button 
                        variant="success" 
                        size="sm"
                        className="flex-grow-1"
                        onClick={() => handleInvestClick(p)}
                      >
                        Invest Now
                      </Button>
                    )}
                  </div>
                </Card.Body>
              </Card>
            </Col>
          ))}
        </Row>
      )}

      <InvestmentModal
        show={showInvestModal}
        onHide={() => setShowInvestModal(false)}
        projectId={selectedProject?.id}
        projectTitle={selectedProject?.title}
        onSuccess={handleInvestSuccess}
      />
    </>
  );
}
