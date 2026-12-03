import type { Company, CurrentUser, Employee, PermissionGroup } from "./domain";
import { hasPermission, isAdminUser, resolvePermissionSet } from "./permission-groups";

/** The assistant is hidden globally until explicitly enabled again. */
export const POP_ASSISTANT_VISIBLE: boolean = false;

/** Match the Pop API's company administrator and task creation requirements. */
export function canUsePop(input: {
  company: Pick<Company, "kind" | "ownerId">;
  currentUser?: CurrentUser | null;
  employees: Employee[];
  permissionGroups: PermissionGroup[];
}) {
  if (!POP_ASSISTANT_VISIBLE || input.company.kind !== "company" || !input.currentUser)
    return false;
  return (
    hasPermission(resolvePermissionSet(input), "tasks.create") &&
    (input.company.ownerId === input.currentUser.id || isAdminUser(input))
  );
}
