const { appendFileSync, readFileSync } = require('node:fs');
const { join } = require('node:path');

const reportPath = join(process.env.RUNNER_TEMP, 'release-pack-summary.md');
let report;
try {
	report = readFileSync(reportPath);
} catch (error) {
	if (error.code === 'ENOENT') {
		process.exit(0);
	}
	throw error;
}

appendFileSync(process.env.GITHUB_STEP_SUMMARY, report);
