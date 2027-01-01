import clsx from 'clsx'
import styles from './Button.module.css'

export default function Button({ variant = 'primary', className, ...props }) {
  return (
    <button
      type="button"
      className={clsx(styles.button, styles[variant], className)}
      {...props}
    />
  )
}
