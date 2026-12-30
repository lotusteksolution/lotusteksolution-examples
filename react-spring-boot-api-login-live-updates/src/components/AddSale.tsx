import { useMutation } from '@tanstack/react-query'
import { type FormEvent, useState } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import Modal from 'react-bootstrap/Modal'
import { addSale } from '../api/orders'

const products = ['Desk lamp', 'Office chair', 'Headphones', 'Speaker', 'Keyboard', 'Monitor']

export function AddSale() {
  const [isOpen, setIsOpen] = useState(false)
  const { mutate, error, isPending } = useMutation({
    mutationFn: (form: FormData) => addSale(String(form.get('customer')), String(form.get('product'))),
    onSuccess: () => setIsOpen(false),
  })

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    mutate(new FormData(event.currentTarget))
  }

  return (
    <>
      <Button onClick={() => setIsOpen(true)}>Add sale</Button>
      <Modal show={isOpen} onHide={() => setIsOpen(false)} centered>
        <Form onSubmit={submit}>
          <Modal.Header closeButton>
            <Modal.Title as="h2" className="h5">
              Add a sale
            </Modal.Title>
          </Modal.Header>
          <Modal.Body>
            {error && <Alert variant="danger">{error.message}</Alert>}
            <Form.Group className="mb-3" controlId="customer">
              <Form.Label>Customer</Form.Label>
              <Form.Control name="customer" maxLength={80} required autoFocus />
            </Form.Group>
            <Form.Group controlId="product">
              <Form.Label>Product</Form.Label>
              <Form.Select name="product">
                {products.map((product) => (
                  <option key={product}>{product}</option>
                ))}
              </Form.Select>
            </Form.Group>
          </Modal.Body>
          <Modal.Footer>
            <Button type="submit" disabled={isPending}>
              Save sale
            </Button>
          </Modal.Footer>
        </Form>
      </Modal>
    </>
  )
}
