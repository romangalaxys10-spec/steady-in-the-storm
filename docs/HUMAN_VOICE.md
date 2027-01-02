# Human voice for AI therapists

Every therapist in this app, including user-created ones, gets the shared human voice block in `app/src/main/java/com/steadyinthestorm/app/ai/AiPrompts.kt`. It is added in `systemPrompt()` for chat, quick SOS, reply lab, debrief, daily loop, roundtable panel answers, chair synthesis and local-model replies. Toolbox JSON generation uses a smaller plain-words note so the JSON output stays clean.

The rules are distilled from public humanization skills fetched from GitHub on 2 January 2027. We kept the writing principles that matter for a live coaching conversation and left out detector-evasion tooling, academic boilerplate rules and language-specific editing workflows.

## Sources fetched

Core prose skills:

- [blader/humanizer](https://github.com/blader/humanizer) (MIT, 29 base patterns)
- [haidrrrry/humanize-ai-writing](https://github.com/haidrrrry/humanize-ai-writing)
- [gencharitaci/humanize-skills](https://github.com/gencharitaci/humanize-skills)
- [lguz/humanize-writing-skill](https://github.com/lguz/humanize-writing-skill)
- [jalaalrd/anti-ai-slop-writing](https://github.com/jalaalrd/anti-ai-slop-writing)
- [harshaneel/humanize](https://github.com/harshaneel/humanize)
- [weijt606/anti-vibe-writing](https://github.com/weijt606/anti-vibe-writing)
- [sirambrosio/humanink](https://github.com/sirambrosio/humanink)
- [asavvin-pixel/unslop](https://github.com/asavvin-pixel/unslop)
- [phuryn/work-humanizer](https://github.com/phuryn/work-humanizer)
- [avikbal-dm/anti-ai-writing-claude-skill](https://github.com/avikbal-dm/anti-ai-writing-claude-skill)
- [advisorita/humanize-ai-writing](https://github.com/advisorita/humanize-ai-writing)
- [Deveshwy/humanize-ai-writing](https://github.com/Deveshwy/humanize-ai-writing)
- [chi-feng/humanizer](https://github.com/chi-feng/humanizer)
- [AIScientists-Dev/academic-humanizer](https://github.com/AIScientists-Dev/academic-humanizer)
- [lynote-ai/best-humanizer-handbook](https://github.com/lynote-ai/best-humanizer-handbook)

Multilingual and specialized skills:

- [letya999/prose-polish-ru](https://github.com/letya999/prose-polish-ru) (Russian)
- [pyojeonglim/humanize-ai-writing](https://github.com/pyojeonglim/humanize-ai-writing) (Korean and English)
- [waylooking-hub/polish-humanizer](https://github.com/waylooking-hub/polish-humanizer) (Polish)
- [ehmo/slopkit](https://github.com/ehmo/slopkit)

Your own repositories:

- [romangalaxys10-spec/StealthHumanizer](https://github.com/romangalaxys10-spec/StealthHumanizer)
- [roman-ryzenadvanced/StealthHumanizer](https://github.com/roman-ryzenadvanced/StealthHumanizer)

The locally installed `humanize` and `humanize-ai-writing` agent skills were also used as references. `humanize` extends `blader/humanizer` under MIT.

## What we kept

- Start with the user's actual message instead of a generic opening or a restatement of the question.
- Plain words, contractions, mixed sentence lengths. No even rhythm, no three-beat filler, no slogan closers.
- Use headings and bullets only when they make the next step easier to see. Required feature headings stay intact because the UI uses some of them.
- Take a stance: name what matters most, what to do next, and what to ignore. No vague "experts say" or balanced hedging.
- Concrete details from the user's own words instead of abstract coaching labels.
- Cut chatbot artifacts ("Great question", "I hope this helps"), inflated vocabulary, negative parallelism ("not just X, but Y"), em dashes, bold on every noun and emoji bullets.

## Why this fits the app

The app's safety limits and the four rules stay in the system prompt. The human voice rules change how those rules are delivered, not what they say. A therapist can still refuse manipulation, insist on safety in a crisis, and give exact BIFF words while sounding like a person talking to a friend in a hard moment.
