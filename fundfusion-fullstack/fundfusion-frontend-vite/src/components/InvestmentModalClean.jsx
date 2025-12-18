import React, { useEffect, useMemo, useState } from 'react';
import { Modal, Button, Form, Alert, Spinner } from 'react-bootstrap';
import investmentService from '../services/investmentService';

export default function InvestmentModalClean({ show, onHide, projectId, projectTitle, onSuccess }) {
  const [plans, setPlans] = useState([]);
  const [selectedPlanId, setSelectedPlanId] = useState('');
  const [amount, setAmount] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const token = localStorage.getItem('ff_token');

  useEffect(() => {
    if (show) fetchPlans();
  }, [show]);

  const fetchPlans = async () => {
    try {
      const res = await investmentService.getInvestmentPlans(token);
      const data = res && res.data ? res.data : res;
      setPlans(Array.isArray(data) ? data : []);
    } catch (err) {
      setError('Unable to load investment plans.');
    }
  };

  const selectedPlan = useMemo(
    () => plans.find((p) => String(p.id) === String(selectedPlanId)),
    [plans, selectedPlanId]
  );

  const handleInvest = async () => {
    setError('');
    if (!selectedPlanId) return setError('Please select a plan.');
    if (!amount || Number(amount) <= 0) return setError('Enter a valid amount.');
    setLoading(true);
    try {
      await investmentService.createInvestment(token, {
        projectId,
        planId: selectedPlanId,
        investedAmount: Number(amount),
      });
      setLoading(false);
      onSuccess && onSuccess();
      onHide && onHide();
    } catch (err) {
      setError(err?.response?.data?.message || 'Investment failed.');
      setLoading(false);
    }
  };

  return (
    <Modal show={show} onHide={onHide} centered>
      <Modal.Header closeButton>
        <Modal.Title>Invest in {projectTitle || 'Project'}</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        {error && (
          <Alert variant="danger" onClose={() => setError('')} dismissible>
            {error}
          </Alert>
        )}

        <Form.Group className="mb-3">
          <Form.Label>Select Investment Plan</Form.Label>
          <Form.Select value={selectedPlanId} onChange={(e) => setSelectedPlanId(e.target.value)}>
            <option value="">-- Choose a plan --</option>
            {plans.map((plan) => (
              <option key={plan.id} value={plan.id}>
                {plan.planName} - {plan.description}
              </option>
            ))}
          </Form.Select>
          {selectedPlan && (
            <small className="text-muted mt-2 d-block">
              <strong>Duration:</strong> {selectedPlan.durationYears} year(s) |{' '}
              <strong>Annual Return:</strong> {selectedPlan.returnPercentagePerAnnum}%
            </small>
          )}
        </Form.Group>

        <Form.Group className="mb-3">
          <Form.Label>Investment Amount (₹)</Form.Label>
          <Form.Control
            type="number"
            placeholder="Enter amount"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            min="0"
          />
          <small className="text-muted">Minimum: ₹1000</small>
        </Form.Group>

        {selectedPlan && amount && (
          <Alert variant="info">
            <strong>Returns Calculation:</strong>
            <br />Investment: ₹{Number(amount).toFixed(2)}
            <br />Duration: {selectedPlan.durationYears} year(s)
            <br />Rate: {selectedPlan.returnPercentagePerAnnum}% p.a.
            <br />
            <strong>
              Total Value at Maturity: ₹
              {(
                Number(amount) * Math.pow(1 + selectedPlan.returnPercentagePerAnnum / 100, selectedPlan.durationYears)
              ).toFixed(2)}
            </strong>
          </Alert>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button variant="secondary" onClick={onHide} disabled={loading}>
          Cancel
        </Button>
        <Button variant="primary" onClick={handleInvest} disabled={loading || !selectedPlan || !amount}>
          {loading ? (
            <>
              <Spinner animation="border" size="sm" className="me-2" /> Investing...
            </>
          ) : (
            'Invest Now'
          )}
        </Button>
      </Modal.Footer>
    </Modal>
  );
}
