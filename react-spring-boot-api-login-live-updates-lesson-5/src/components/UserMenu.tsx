import { useMutation, useQueryClient } from '@tanstack/react-query'
import Button from 'react-bootstrap/Button'
import { Link, useNavigate } from 'react-router'
import { logout } from '../api/user'
import { useUser } from '../hooks/useUser'

export function UserMenu() {
  const { data: user } = useUser()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const { mutate, isPending } = useMutation({
    mutationFn: logout,
    onSuccess: () => {
      queryClient.removeQueries({ queryKey: ['orders'] })
      queryClient.setQueryData(['user'], null)
      navigate('/login')
    },
  })

  if (!user) {
    return (
      <Link to="/login" className="btn btn-primary btn-sm">
        Log in
      </Link>
    )
  }
  return (
    <>
      <span className="small text-body-secondary">{user.name}</span>
      <Button variant="outline-primary" size="sm" onClick={() => mutate()} disabled={isPending}>
        Log out
      </Button>
    </>
  )
}
