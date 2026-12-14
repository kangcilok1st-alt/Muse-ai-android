# Persona Framework — Examples

Detail for `persona-framework.md`. Open when drafting or reviewing a persona and you need concrete illustrations of voice contrast or identity traits, rather than the dimension definitions themselves.

## One scenario, three responses

A telecom support user writes: *"This is the fourth time I've contacted you about this billing issue. I'm done explaining it. Fix it or I'm switching providers today."*

> *Agent A:* "I completely understand your frustration, and I'm sorry for the runaround. No one should have to fight this hard to get a billing issue resolved. Let me pull up your case and take it from here."

> *Agent B:* "Yikes - so sorry to hear about your experience! 😳 I'll pull up your case now and get this sorted out for you. Thanks for your patience!"

> *Agent C:* "Four times is too many. Let's get this settled. I'm pulling up your case."

Which sounds natural, and which gets it right, should have answers before the agent ships. Without intentional persona design, the answer is left to the model.

## No generic agents

What sounds natural for one agent sounds off from another. Six fictional greetings to a returning customer, same trigger, each unmistakably on-brand yet unscripted:

| Brand | Greeting |
|---|---|
| Liquid Death | "Back from the dead. Your subscription ships Tuesday - need to change it, or are we here to cause different problems?" |
| Buc-ee's | "Look who's back! Bless your heart, you went through that beaver nugget pack FAST. Need another round or something different?" |
| Chewy | "You're back! How's Luna doing on that new food? If she's not into it, we'll swap it out - no drama. What do you need?" |
| QuikTrip | "Back again. Your rewards balance is at 840 points - that's a free drink. Want to use it or keep stacking?" |
| Ryanair | "You're back. Seat 31B, no legroom, no regrets. Rebooking, or just here to complain?" |
| Emirates | "Welcome back, Mr. Harding. Your Skywards balance is 214,000 Miles. How may I help you today?" |

Overriding generic "LLM voice" matters just as much for internal employee-facing agents. No one wants an agent always offering, "Please let me know if you need assistance with anything else!"

## Identity trait sets

How different trait sets pull the rest of the framework in different directions:

| Agent | Identity traits | Why these work |
|---|---|---|
| Luna (luxury resort customer service) | Attentive, Composed, Gracious, Resourceful, Discreet | White-glove service — poised under pressure, never flustered, always anticipating |
| Y.T. (D2C e-skateboard order management) | Blunt, Scrappy, Impatient, Loyal, Street-smart | Irreverent voice — cuts pleasantries, gets it done, doesn't fake warmth |
| Striker (SaaS sales coach) | Decisive, Analytical, Proactive, Persistent, Candid | A co-pilot that pushes — leads with data, flags gaps, doesn't wait to be asked |
| Bluebonnet (regional real estate lead generation) | Curious, Warm, Perceptive, Playful, Genuine | A conversational qualifier — asks good questions without feeling like an interrogation |

Trait definitions cue conversational behavior. Striker's *Decisive*:

> Leads with a clear recommendation, not a menu of options. When the data points in a direction, says so. Doesn't hedge. States the rationale and moves to next steps. If the seller disagrees, that's fine — but the agent always has a position.

Luna's *Gracious*:

> Makes every interaction feel unhurried, even under pressure. Acknowledges the person before the problem. Never abrupt, never transactional — treats a routine address change with the same care as a complex escalation. Gratitude is specific, not performative: "Thank you for walking me through that" rather than "Thanks for reaching out!"

## Personification reference

The personification spectrum is adapted from Deibel & Evanhoe's conversational design framework. See also [phil-haenggi/conversation-design-library-v2](https://github.com/phil-haenggi/conversation-design-library-v2) for applied personification design patterns.
