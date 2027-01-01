import { Component } from 'react';
import { Alert, Button } from 'react-bootstrap';

export default class SectionBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError() {
    return { hasError: true };
  }

  componentDidCatch(error) {
    if (this.props.onError) {
      this.props.onError(error);
    }
  }

  handleReset = () => {
    this.setState({ hasError: false });
  };

  render() {
    if (this.state.hasError) {
      return (
        <Alert variant="warning" role="alert">
          <div className="d-flex justify-content-between align-items-center gap-3">
            <span>{this.props.sectionName} could not be displayed right now.</span>
            <Button size="sm" variant="outline-dark" onClick={this.handleReset}>
              Try again
            </Button>
          </div>
        </Alert>
      );
    }

    return this.props.children;
  }
}
