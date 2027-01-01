import { Alert, Badge, Button, Card } from 'react-bootstrap';

export default function InventoryPanel({ inventory, onAddToCart }) {
  const isAvailable = inventory?.status === 'OK' && inventory.data;

  return (
    <Card className="shadow-sm h-100">
      <Card.Body>
        <Card.Title as="h5">Availability</Card.Title>
        {isAvailable ? (
          <div className="mb-3">
            <Badge bg={inventory.data.inStock ? 'success' : 'secondary'}>
              {inventory.data.inStock
                ? `${inventory.data.availableCount} in stock`
                : 'Out of stock'}
            </Badge>
          </div>
        ) : (
          <Alert variant="warning" className="py-2 mb-3">
            {inventory?.message || 'Live stock check is temporarily unavailable.'}
          </Alert>
        )}

        <Button
          variant="primary"
          disabled={isAvailable && !inventory.data.inStock}
          onClick={onAddToCart}
        >
          {isAvailable ? 'Add to Cart' : 'Add to Cart (verify at checkout)'}
        </Button>
      </Card.Body>
    </Card>
  );
}
