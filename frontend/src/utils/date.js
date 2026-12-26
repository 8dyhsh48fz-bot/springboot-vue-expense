// Local-timezone date helpers. Avoid Date#toISOString(), which is UTC
// and can shift the calendar day/month near midnight in local time.

function pad(value) {
  return String(value).padStart(2, '0')
}

// YYYY-MM-DD in local time.
export function formatLocalDate(date = new Date()) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

// YYYY-MM in local time.
export function formatLocalMonth(date = new Date()) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}`
}
