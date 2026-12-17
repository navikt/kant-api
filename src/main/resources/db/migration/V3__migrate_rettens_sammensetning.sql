UPDATE saksdata
SET kvalitetsvurdering = jsonb_set(
    kvalitetsvurdering,
    '{rettensSammensetning,rettensSammensetning}',
    '"TRE_JURIDISKE_MEDLEMMER_TRRL_7_TREDJE_LEDD"'::jsonb,
    false
)
WHERE kvalitetsvurdering ->> 'type' = 'ANKE_ITR_V1'
  AND kvalitetsvurdering #>> '{rettensSammensetning,rettensSammensetning}' = 'TRE_JURIDISKE_MEDLEMMER';
