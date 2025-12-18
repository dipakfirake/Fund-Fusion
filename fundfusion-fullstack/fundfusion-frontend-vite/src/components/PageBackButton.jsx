import React from 'react';
import { Button } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';

export default function PageBackButton({ className }) {
  const navigate = useNavigate();
  const canGoBack = typeof window !== 'undefined' && window.history && window.history.length > 1;
  if (!canGoBack) return null;

  return (
    <Button
      variant="link"
      onClick={() => navigate(-1)}
      aria-label="Go back"
      className={className}
      style={{ padding: '0.25rem 0.5rem', lineHeight: 1 }}
    >
      <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden>
        <polyline points="15 18 9 12 15 6"></polyline>
      </svg>
    </Button>
  );
}
