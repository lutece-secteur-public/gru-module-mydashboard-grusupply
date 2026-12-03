-- liquibase formatted sql
-- changeset mydashboard-grusupply:update_db_mydashboard-grusupply-1.0.3-1.0.4.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=database() AND table_name='mydashboard_grusupply_tag_demand_type'
--
-- Structure for table mydashboard_grusupply_tag_demand_type
--

DROP TABLE IF EXISTS mydashboard_grusupply_tag_demand_type;
CREATE TABLE mydashboard_grusupply_tag_demand_type (
id int AUTO_INCREMENT,
id_demand_type int NOT NULL,
tag varchar(255) NOT NULL,
PRIMARY KEY (id)
);