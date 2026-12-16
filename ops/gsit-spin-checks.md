# GSit spin verification

The proposed cutoff is Devotee. Confirm the listed groups and save the existing global and contextual nodes first. The commands target the previous global default denial only. Stop if default has a different explicit value, if LuckPerms apply-regex is disabled or if a lower rank inherits a broad grant such as gsit.* that would override the fallback. Do not change server-wide settings to apply this rule.

Use gsit-spin-luckperms.txt in order. The anchored fallback matches only gsit.spin. Explicit grants take precedence even when default and donor are both direct parents of equal weight. Verify the fallback was saved before removing the previous exact denial. No parent or weight changes are needed.

Run lp user <name> permission check gsit.spin for default and Avid (false), Devotee, Glorious and their listed founder variants (true). Include mixed parents, temporary ranks and a direct user denial. Verify /spin and sneak in game. Group-only checks missed the original conflict.

To roll back, restore the saved exact default rule first, then the saved rank nodes and regex state. If the fallback was absent before, remove it with lp group default permission unset r=^gsit[.]spin$.
