import styles from './ProgressBar.module.css'

export default function ProgressBar({ label, percent }) {
  return (
    <div
      className={styles.track}
      role="progressbar"
      aria-label={label}
      aria-valuemin={0}
      aria-valuemax={100}
      aria-valuenow={percent}
      style={{ '--progress': `${percent}%` }}
    >
      <div className={styles.fill} />
    </div>
  )
}
