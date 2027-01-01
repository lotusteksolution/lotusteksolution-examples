import { useId } from 'react';
import { Form } from 'react-bootstrap';

export function TextField({ label, ref, ...props }) {
  const id = useId();

  return (
    <Form.Group className="mb-3" controlId={id}>
      <Form.Label>{label}</Form.Label>
      <Form.Control ref={ref} type="text" {...props} />
    </Form.Group>
  );
}
