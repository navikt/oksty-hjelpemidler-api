WHENEVER SQLERROR CONTINUE; --[COMMIT | ROLLBACK | NONE]

ACCEPT passord PROMPT 'Skriv inn passordet som HJELPEMIDLER_API skal ha: ' HIDE
CREATE USER HJELPEMIDLER_API IDENTIFIED BY &passord;
GRANT CREATE SESSION TO HJELPEMIDLER_API;

--Grant SELECT access to the view exposing adresse data
GRANT SELECT ON apps.xxrtv_digihot_oebs_adr_fnr_v TO HJELPEMIDLER_API;
--Grant EXECUTE access to procedure used to retrieve brukernummer and status
GRANT EXECUTE ON apps.xxrtv_hz_digihot_brukerinfo_pkg TO HJELPEMIDLER_API;
--Grant EXECUTE access to procedure used to retrieve brukerpass
GRANT EXECUTE ON apps.xxrtv_digihot_brukerpass_pkg TO HJELPEMIDLER_API;


-- Grant access to the log table for the API user, so it can write logs of API calls.
GRANT SELECT ON XXRTV.XXRTV_HJELPEMIDLER_API_LOGG TO HJELPEMIDLER_API;
GRANT UPDATE ON XXRTV.XXRTV_HJELPEMIDLER_API_LOGG TO HJELPEMIDLER_API;
GRANT INSERT ON XXRTV.XXRTV_HJELPEMIDLER_API_LOGG TO HJELPEMIDLER_API;
GRANT DELETE ON XXRTV.XXRTV_HJELPEMIDLER_API_LOGG TO HJELPEMIDLER_API;
-- Sequences only need SELECT privileges, so we grant that to the API user.
GRANT SELECT ON XXRTV.XXRTV_HJELPEMIDLER_API_SEQ TO HJELPEMIDLER_API;
