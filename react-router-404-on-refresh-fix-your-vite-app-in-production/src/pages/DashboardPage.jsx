import { Badge, Button, Card, Col, Row } from 'react-bootstrap';
import { Link } from 'react-router';
import { projects } from '../data/projects';

export default function DashboardPage() {
  return (
    <>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h1 className="h3 mb-1">Deployment Dashboard</h1>
          <p className="text-muted mb-0">
            Navigate to any nested route and refresh the page to verify SPA fallback.
          </p>
        </div>
        <Button as={Link} to="/projects" variant="primary">
          View Projects
        </Button>
      </div>

      <Row className="g-3">
        {projects.map((project) => (
          <Col md={4} key={project.id}>
            <Card className="h-100 shadow-sm">
              <Card.Body>
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <Card.Title className="h5 mb-0">{project.name}</Card.Title>
                  <Badge bg={project.status === 'Healthy' ? 'success' : 'warning'}>
                    {project.status}
                  </Badge>
                </div>
                <Card.Text className="text-muted small mb-3">
                  Target: {project.target}
                </Card.Text>
                <Button
                  as={Link}
                  to={`/projects/${project.id}/settings`}
                  variant="outline-primary"
                  size="sm"
                >
                  Open Settings
                </Button>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>
    </>
  );
}
