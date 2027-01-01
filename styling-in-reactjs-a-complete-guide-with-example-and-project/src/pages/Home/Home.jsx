import { useState } from 'react'
import styles from './Home.module.css'
import Button from '../../components/Button/Button.jsx'
import ProgressBar from '../../components/ProgressBar/ProgressBar.jsx'

export default function Home() {
  const [used, setUsed] = useState(80)

  return (
    <main className={styles.card}>
      <h1 className={styles.title}>Your storage</h1>
      <p>{used}% used</p>
      <ProgressBar label="Storage used" percent={used} />
      <div className={styles.actions}>
        <Button className={styles.upgrade} onClick={() => setUsed(20)}>
          Upgrade plan
        </Button>
        <Button onClick={() => setUsed(used - 10)} disabled={used < 10}>
          Delete old files
        </Button>
        <Button variant="secondary" onClick={() => setUsed(80)}>
          Reset
        </Button>
      </div>
    </main>
  )
}
