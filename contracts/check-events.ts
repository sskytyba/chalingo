import { readdirSync, readFileSync } from "node:fs";
import { Ajv2020 } from "ajv/dist/2020.js";
import addFormats from "ajv-formats";

// Every event schema must be valid JSON Schema 2020-12 and require eventId.
const directory = new URL("events/", import.meta.url);
const ajv = new Ajv2020({ strict: true });
addFormats.default(ajv);

const files = readdirSync(directory).filter((name) => name.endsWith(".schema.json"));
if (files.length === 0) throw new Error("contracts/events has no schemas");

for (const file of files) {
  const validate = ajv.compile(JSON.parse(readFileSync(new URL(file, directory), "utf8")));
  if (!validate({ eventId: "019b0000-0000-7000-8000-000000000000" })) {
    throw new Error(`${file}: ${ajv.errorsText(validate.errors)}`);
  }
  if (validate({}) || validate({ eventId: "not-a-uuid" })) {
    throw new Error(`${file}: eventId must be a required UUID`);
  }
  console.log(`${file}: ok`);
}
