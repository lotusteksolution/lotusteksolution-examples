import { Badge, Button, Card, Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { projects } from '../data/projects';

export default function ProjectsPage() {
  return (
    <Card className="shadow-sm">
      <Card.Header className="bg-white">
        <h1 className="h4 mb-0">Projects</h1>
      </Card.Header>
      <Table responsive hover className="mb-0">
        <thead>
          <tr>
            <th>ID</th>
            <th>Project</th>
            <th>Target</th>
            <th>Status</th>
            <th className="text-end">Action</th>
          </tr>
        </thead>
        <tbody>
          {projects.map((project) => (
            <tr key={project.id}>
              <td>{project.id}</td>
              <td>{project.name}</td>
              <td>{project.target}</td>
              <td>
                <Badge bg={project.status === 'Healthy' ? 'success' : 'warning'}>
                  {project.status}
                </Badge>
              </td>
              <td className="text-end">
                <Button
                  as={Link}
                  to={`/projects/${project.id}/settings`}
                  variant="outline-secondary"
                  size="sm"
                >
                  Settings
                </Button>
              </td>
            </tr>
          ))}
        </tbody>
      </Table>
    </Card>
  );
}
