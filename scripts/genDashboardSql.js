const fs = require('fs')
const path = require('path')

let tsContent = fs.readFileSync(path.join(__dirname, '../frontend/src/mock/dashboardLayouts.ts'), 'utf-8')

tsContent = tsContent.replace('export const dashboardLayouts: Record<string, any[]> = ', 'var dashboardLayouts = ')
tsContent = tsContent.replace(/export default dashboardLayouts/g, '')

tsContent = tsContent.replace(/: any\b/g, '')
tsContent = tsContent.replace(/: number\b/g, '')
tsContent = tsContent.replace(/: string\b/g, '')
tsContent = tsContent.replace(/: boolean\b/g, '')
tsContent = tsContent.replace(/function random\(min: number, max: number\)/, 'function random(min, max)')

eval(tsContent)

const codes = Object.keys(dashboardLayouts)

for (const code of codes) {
  const layout = dashboardLayouts[code]
  const jsonStr = JSON.stringify(layout)
  const escaped = jsonStr.replace(/'/g, "''")
  console.log(`UPDATE bi_dashboard SET layout_json = '${escaped}'::text WHERE dashboard_code = '${code}';`)
}
