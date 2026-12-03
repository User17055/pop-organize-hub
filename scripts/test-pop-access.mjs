import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import test from "node:test";
import ts from "typescript";

async function moduleUrl(file, dependencies = {}) {
  let js = ts.transpileModule(await readFile(new URL(file, import.meta.url), "utf8"), {
    compilerOptions: { module: ts.ModuleKind.ESNext },
  }).outputText;
  for (const [name, url] of Object.entries(dependencies))
    js = js.replaceAll(JSON.stringify(name), JSON.stringify(url));
  return `data:text/javascript;base64,${Buffer.from(js).toString("base64")}`;
}
const domain = await moduleUrl("../src/lib/domain.ts");
const { allPermissionKeys } = await import(domain);
const groups = await moduleUrl("../src/lib/permission-groups.ts", { "./domain": domain });
const { canUsePop } = await import(
  await moduleUrl("../src/lib/pop-access.ts", { "./permission-groups": groups })
);
function fixture(role = "Médico veterinário", canCreateTasks = true) {
  const person = {
    id: "vet",
    name: "Veterinário",
    role,
    departmentId: "med",
    permissionGroupId: "staff",
    status: "active",
    canCreateTasks,
  };
  return {
    company: { kind: "company", ownerId: "owner" },
    currentUser: person,
    employees: [person],
    permissionGroups: [{ id: "staff", permissions: ["tasks.create"] }],
  };
}
test("a veterinarian allowed to create tasks cannot open AI", () => {
  assert.equal(canUsePop(fixture()), false);
});
test("a veterinarian without creation permission cannot open AI", () => {
  assert.equal(canUsePop(fixture("Médico veterinário", false)), false);
});
test("a manager with task creation permission cannot open AI", () => {
  assert.equal(canUsePop(fixture("Gestor")), false);
});
test("an administrator cannot open AI while it is globally hidden", () => {
  assert.equal(canUsePop(fixture("Administrador")), false);
});
test("the company owner cannot open AI while it is globally hidden", () => {
  const input = fixture();
  input.company.ownerId = input.currentUser.id;
  assert.equal(canUsePop(input), false);
});
test("AI stays unavailable in personal workspaces and without a session", () => {
  const input = fixture("Administrador");
  input.company.kind = "personal";
  assert.equal(canUsePop(input), false);
  input.company.kind = "company";
  input.currentUser = null;
  assert.equal(canUsePop(input), false);
});
test("full administrator permissions cannot override global hiding", () => {
  const input = fixture();
  input.permissionGroups[0].permissions = allPermissionKeys;
  assert.equal(canUsePop(input), false);
  input.currentUser.canCreateTasks = false;
  assert.equal(canUsePop(input), false);
});
