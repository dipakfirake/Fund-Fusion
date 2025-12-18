import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Button, Alert, Spinner, Badge } from 'react-bootstrap';
import axios from 'axios';
import './Dashboard.css';
import PageBackButton from '../components/PageBackButton.jsx';

const UserDashboard = () => {
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const token = localStorage.getItem('ff_token');

  useEffect(() => {
    fetchDashboard();
  }, []);

  const fetchDashboard = async () => {
    try {
      const response = await axios.get('http://localhost:8081/api/investments/dashboard', {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      setDashboard(response.data);
      setError('');
    } catch (err) {
      const status = err.response?.status;
      if (status === 401) {
        setError('Please login to view your dashboard');
      } else {
        setError(err.response?.data?.error || 'Failed to load dashboard');
      }
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <Spinner animation="border" />;

  return (
    <Container className="mt-5">
      <PageBackButton className="mb-2" />
      <h1 className="mb-4">Investment Dashboard</h1>

      {error && <Alert variant="danger">{error}</Alert>}

      {dashboard && (
        <>
          <Row className="mb-4">
            <Col md={3} className="mb-3">
              <Card className="summary-card">
                <Card.Body>
                  <h6>Total Invested</h6>
                  <h3 className="text-success">₹{dashboard.totalInvestedAmount?.toFixed(2)}</h3>
                </Card.Body>
              </Card>
            </Col>
            <Col md={3} className="mb-3">
              <Card className="summary-card">
                <Card.Body>
                  <h6>Current Value</h6>
                  <h3 className="text-info">₹{dashboard.totalCurrentValue?.toFixed(2)}</h3>
                </Card.Body>
              </Card>
            </Col>
            <Col md={3} className="mb-3">
              <Card className="summary-card">
                <Card.Body>
                  <h6>Total Profit</h6>
                  <h3 className="text-primary">₹{dashboard.totalCurrentProfit?.toFixed(2)}</h3>
                </Card.Body>
              </Card>
            </Col>
            <Col md={3} className="mb-3">
              <Card className="summary-card">
                <Card.Body>
                  <h6>Profit %</h6>
                  <h3 className="text-warning">{dashboard.profitPercentage?.toFixed(2)}%</h3>
                </Card.Body>
              </Card>
            </Col>
          </Row>

          <Row className="mb-4">
            <Col>
              <h3>Your Investments ({dashboard.totalInvestments})</h3>
              {dashboard.investments && dashboard.investments.length > 0 ? (
                <div className="table-responsive">
                  <table className="table table-hover">
                    <thead className="table-dark">
                      <tr>
                        <th>Project</th>
                        <th>Invested Amount</th>
                        <th>Return %</th>
                        <th>Current Value</th>
                        <th>Profit</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {dashboard.investments.map(inv => (
                        <tr key={inv.id}>
                          <td>{inv.projectTitle}</td>
                          <td>₹{inv.investedAmount?.toFixed(2)}</td>
                          <td>{inv.annualReturnPercentage}% p.a.</td>
                          <td className="text-success">₹{inv.currentValue?.toFixed(2)}</td>
                          <td className="text-primary">₹{inv.currentProfit?.toFixed(2)}</td>
                          <td><Badge bg="success">{inv.status}</Badge></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              ) : (
                <Alert variant="info">No investments yet</Alert>
              )}
            </Col>
          </Row>

          <Row>
            <Col>
              <h3>Investment Opportunities</h3>
              {dashboard.recommendedProjects && dashboard.recommendedProjects.length > 0 ? (
                <Row>
                  {dashboard.recommendedProjects.map(project => (
                    <Col md={4} key={project.id} className="mb-3">
                      <Card className="h-100 project-card">
                        <Card.Body>
                          <Card.Title>{project.title}</Card.Title>
                          <Card.Text>{project.description?.substring(0, 100)}...</Card.Text>
                          <div className="mb-2">
                            <Badge bg="primary">ROI: {project.profitPercentagePerAnnum}% p.a.</Badge>
                          </div>
                          <div className="mb-2">
                            <small className="text-muted">
                              Raised: ₹{project.raisedAmount?.toFixed(0)} / ₹{project.targetAmount?.toFixed(0)}
                            </small>
                          </div>
                          <Button variant="primary" size="sm" className="w-100">
                            Invest Now
                          </Button>
                        </Card.Body>
                      </Card>
                    </Col>
                  ))}
                </Row>
              ) : (
                <Alert variant="info">No investment opportunities available</Alert>
              )}

              {dashboard.availablePlans && dashboard.availablePlans.length > 0 && (
                <div className="mt-4">
                  <h5>Active Investment Plans</h5>
                  <div className="d-flex gap-2">
                    {dashboard.availablePlans.map(plan => (
                      <div key={plan.id} className="p-3 border rounded">
                        <strong>{plan.planName}</strong>
                        <div>{plan.returnPercentagePerAnnum}% p.a. • {plan.durationYears} year(s)</div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </Col>
          </Row>
        </>
      )}
    </Container>
  );
};

export default UserDashboard;
