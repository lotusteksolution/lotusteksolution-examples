import { useRef } from 'react';
import { Button, ListGroup } from 'react-bootstrap';

export function TrackList({ tracks }) {
  const nodesRef = useRef(new Map());

  function scrollToTrack(id) {
    nodesRef.current.get(id)?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  }

  return (
    <>
      <Button className="mb-3" onClick={() => scrollToTrack(tracks.at(-1).id)}>
        Go to last track
      </Button>
      <ListGroup style={{ maxHeight: 180, overflowY: 'auto' }}>
        {tracks.map((track) => (
          <ListGroup.Item
            key={track.id}
            ref={(node) => {
              const nodes = nodesRef.current;
              nodes.set(track.id, node);
              return () => {
                nodes.delete(track.id);
              };
            }}
          >
            {track.title}
          </ListGroup.Item>
        ))}
      </ListGroup>
    </>
  );
}
