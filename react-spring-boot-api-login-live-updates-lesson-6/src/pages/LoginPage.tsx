import { useMutation, useQueryClient } from '@tanstack/react-query'
import type { FormEvent } from 'react'
import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Form from 'react-bootstrap/Form'
import { useLocation, useNavigate } from 'react-router'
import { isUnauthorized } from '../api/http'
import { login } from '../api/user'

export function LoginPage() {
  const navigate = useNavigate()
  const from: string | undefined = useLocation().state?.from
  const queryClient = useQueryClient()
  const { mutate, error, isPending } = useMutation({
    mutationFn: (form: FormData) => login(String(form.get('username')), String(form.get('password'))),
    onSuccess: async () => {
      queryClient.removeQueries({ queryKey: ['orders'] })
      await queryClient.invalidateQueries({ queryKey: ['user'] })
      navigate(from ?? '/dashboard', { replace: true })
    },
  })

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    mutate(new FormData(event.currentTarget))
  }

  return (
    <Card body className="mx-auto mt-4 p-2" style={{ maxWidth: 400 }}>
      <h1 className="h4 fw-bold mb-3">Log in</h1>
      {from && !error && <Alert variant="info">Please log in to continue.</Alert>}
      {error && (
        <Alert variant="danger">
          {isUnauthorized(error) ? 'Wrong username or password.' : error.message}
        </Alert>
      )}
      <Form onSubmit={submit}>
        <Form.Group className="mb-3" controlId="username">
          <Form.Label>Username</Form.Label>
          <Form.Control name="username" autoComplete="username" required autoFocus />
        </Form.Group>
        <Form.Group className="mb-3" controlId="password">
          <Form.Label>Password</Form.Label>
          <Form.Control name="password" type="password" autoComplete="current-password" required />
        </Form.Group>
        <Button type="submit" className="w-100" disabled={isPending}>
          {isPending ? 'Logging in...' : 'Log in'}
        </Button>
      </Form>
    </Card>
  )
}
