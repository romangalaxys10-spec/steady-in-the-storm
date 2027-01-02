# Upgrades and data retention

An in-place Android update from 2.2.0 or newer to 2.5.0 keeps all existing app data. There is no version-based reset on startup.

## Where data lives

| Data | Storage | Key or table |
| --- | --- | --- |
| Theme, language, language mode, 24-hour freeze, custom phrasebook scripts, daily audits and mornings | `steady_prefs` SharedPreferences | `theme`, `language`, `lang_mode`, `freeze_end`, `freeze_completed`, `custom_scripts`, `audits`, `mornings` |
| AI mode, active provider, active local model, output language, memory and toolbox toggles, active therapist, roundtable settings, configured providers and API keys, custom local models | `steady_ai` SharedPreferences | `ai_enabled`, `active_provider_id`, `active_local_model_id`, `output_language`, `auto_memory`, `memory_in_prompt`, `auto_toolbox`, `active_therapist_id`, `roundtable_enabled`, `roundtable_therapist_ids`, `providers`, `custom_local_models` |
| Chats, messages, memories, saved guidance, therapist personas, toolbox items | `steady_memory.db` SQLite | `conversations`, `messages`, `memories`, `insights`, `therapists`, `toolbox_items` |

No preference key was removed between the 2.2.0 source baseline and 2.5.0. New preferences are additive and fall back to their defaults only when absent.

`AppDatabase` is at schema version 2. The 1 to 2 upgrade adds columns to `conversations` and `messages` and creates the `therapists` and `toolbox_items` tables with `CREATE TABLE IF NOT EXISTS`. It never drops a table or deletes rows. Default therapists and toolbox items are seeded only when their tables are empty.

`SteadyApp` reads existing preferences on launch. It does not overwrite providers, API keys or therapist selections during startup.

Android Auto Backup stays off (`allowBackup="false"`). Provider keys and remote backup tokens stay on the phone and are never sent to Google Backup. An in-place update keeps the app-private data directory intact, so this setting does not affect normal updates.

## Signature caveat for 2.1.0

Version 2.1.0 was signed with an older release key. Versions 2.2.0 through 2.5.0 use a new local key. Android refuses to install a new APK over an app signed with a different key, so upgrading directly from 2.1.0 requires uninstalling the old app first. Uninstall deletes app-private preferences and the SQLite database.

If you are already on 2.2.0 or newer, you can update in place to 2.5.0 and keep everything. If you need to uninstall for any reason, use Backup to export a JSON file with API keys included, then restore it after installing the new APK.

If you are still on 2.1.0, that build has no in-app backup export, so settings and providers cannot be carried over automatically. An in-place migration from 2.1.0 would need the original 2.1.0 signing key to produce a matching APK.

## Quick check after updating

1. Open AI & Models. Your providers, selected model and API keys should still be listed.
2. Open More. Your language, theme, memories, therapists and toolbox should match the previous version.
3. Open Coach. Earlier conversations should still appear in History.
