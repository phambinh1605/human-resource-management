#!/bin/sh
echo "Replacing env constants in JS"

keys="GATEWAY"

for file in ./browser/*.js;do
  echo "Processing $file ..."
  for key in $keys; do
    value=$(eval echo \$"$key")
    echo "replace \${$key} by $value"
    sed -i 's#'"\${$key}"'#'"$value"'#g' "$file"
  done
done

exec "$@"
