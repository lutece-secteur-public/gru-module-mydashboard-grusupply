-- liquibase formatted sql
-- changeset mydashboard-grusupply:create_db_mydashboard-grusupply.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=database() AND table_name='mydashboard_grusupply_demand'
--
-- Structure for table mydashboard_grusupply_demand
--

DROP TABLE IF EXISTS mydashboard_grusupply_demand;
CREATE TABLE mydashboard_grusupply_demand (
demand_id int NOT NULL,
is_read smallint(1) default '0' NOT NULL,
PRIMARY KEY (demand_id)
);
