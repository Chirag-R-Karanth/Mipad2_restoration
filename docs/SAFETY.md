# Safety, backup and restoration

Phase 0 read-only. Never equate USB debugging with permission to wipe. Owner asked for an installer ultimately, not irreversible automatic action today.

## Before any write
- Confirm one physical device, non-swollen battery and safe temperature; maintain reliable power/data cable; no unattended charging on suspect battery. If swelling, heat, odor or damage: disconnect if safe and seek repair, do not continue.
- Inventory user data via owner-assisted review; copy owner-selected files to encrypted PC storage with hash/spot-open verification. ADB backup on old Android may omit app data, encryption keys or private data: explicitly list gaps. App credentials re-entered manually. Preserve original launcher.
- Document proposed writes, expected result, side effects, rollback commands and recovery path; get explicit approval, one operation class at a time.
- Start with reversible APK install of locally built, signed, checked package (no overwrite or downgrades silently). Confirm exact identity. Use Settings to select default launcher only after smoke tests. Keep Settings/back/stock launcher available. Uninstalling Satyavan deletes its local app data, so export first with consent.
- Debloat later, only verified individually noncritical packages, reversible per-user disable where tested. Never run mass `pm uninstall`, `disable-user` or blacklist scripts. Log prior state and reversals. Stop on unexpected errors.

## Firmware (not included as an installer)
No factory reset/flashing automation shipped. Before a proposed ROM change, obtain exact hardware/codename/bootloader/partition metadata, trustworthy compatible ROM/recovery package with verified hashes/provenance, verified backup + recovery plan including MI/Google account lock considerations, fully supported drivers, sufficient charge per trusted guide and owner confirmation. If no recoverable path, stop. Never flash blindly from generic commands. Avoid tools that bypass account locks or boot protections.

## Legacy security
Android 5.1 is unpatched. Use isolated trusted network/guest VLAN with only necessary access, no exposed remote debugging, no open Internet services, no banking/mail on tablet; avoid primary Google account or sensitive CCTV credentials unless risk and supported auth are explicitly evaluated. Do not disable certificate checks, install unverified APKs, or use credentials in logs. Disable USB debugging after configuration unless actively needed; keep local recovery instructions. For cloud-connected home features, accept only official authenticated integrations where supported.
