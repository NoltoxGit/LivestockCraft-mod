#!/usr/bin/env bash
# Fail if a built jar contains a file outside the allowlist below, so local files
# (.env, run/, configs, credentials, caches...) can never be shipped by mistake.
#
# Usage: scripts/check-jar-contents.sh <jar>...
# Checks mod jars (*.class) and sources jars (*.java) alike.
set -euo pipefail

if [[ $# -eq 0 ]]; then
	echo "Usage: $0 <jar>..." >&2
	exit 2
fi

# Extended regular expressions, matched against the whole entry path.
ALLOWED=(
	'.*/'                                                 # directories
	'META-INF/MANIFEST\.MF'
	'META-INF/neoforge\.mods\.toml'
	'fabric\.mod\.json'
	'livestockcraft\.mixins\.json'
	'aw/[0-9.]+\.(accesswidener|cfg)'
	'assets/icon\.png'
	'assets/livestockcraft/.+\.(json|png|ogg|mcmeta)'
	'data/livestockcraft/.+\.json'
	'data/minecraft/tags/.+\.json'
	'data/c/tags/.+\.json'                                # common tags (c:buckets/milk)
	'fr/noltox/livestockcraft/.+\.(class|java)'
)
pattern="^($(IFS='|'; echo "${ALLOWED[*]}"))$"

status=0
for jar in "$@"; do
	if [[ ! -f "$jar" ]]; then
		echo "::error::Jar not found: $jar"
		status=1
		continue
	fi
	# Use the build JDK and fail closed if the archive cannot be listed.
	if ! entries="$(jar tf "$jar" | tr -d '\r')" || [[ -z "$entries" ]]; then
		echo "::error file=${jar}::Empty or unreadable jar"
		status=1
		continue
	fi
	unexpected="$(grep -vE "$pattern" <<< "$entries" || [[ $? == 1 ]])"
	if [[ -n "$unexpected" ]]; then
		echo "::error file=${jar}::Unexpected files in $(basename "$jar"):"
		sed 's/^/  /' <<< "$unexpected"
		status=1
	else
		echo "OK: $(basename "$jar") ($(wc -l <<< "$entries") entries)"
	fi
done
exit "$status"
