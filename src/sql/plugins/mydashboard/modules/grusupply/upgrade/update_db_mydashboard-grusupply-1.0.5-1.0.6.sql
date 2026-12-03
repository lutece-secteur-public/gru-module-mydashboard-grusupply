-- liquibase formatted sql
-- changeset mydashboard-grusupply:update_db_mydashboard-grusupply-1.0.5-1.0.6.sql
-- preconditions onFail:MARK_RAN onError:WARN
--
-- The table mydashboard_grusupply_tag_demand_type is not used anymore:
-- DemandType now stores the tags in the metadata field
-- /!\ WARNING /!\ EXECUTE THE SCRIPT IN THE "migration" FOLDER FIRST TO NOT LOSE THE EXISTING TAGS
--

DROP TABLE IF EXISTS mydashboard_grusupply_tag_demand_type;
