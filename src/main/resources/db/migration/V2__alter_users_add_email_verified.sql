-- CREATE TABLE roles (
--                        id UUID PRIMARY KEY,
--                        name VARCHAR(50) NOT NULL UNIQUE
-- );
--
-- CREATE TABLE users (
--                        id UUID PRIMARY KEY,
--                        name VARCHAR(100) NOT NULL,
--                        email VARCHAR(255) NOT NULL UNIQUE,
--                        password_hash VARCHAR(255) NOT NULL,
--                        phone VARCHAR(20),
--                        enabled BOOLEAN NOT NULL DEFAULT TRUE,
--                        email_verified BOOLEAN NOT NULL DEFAULT FALSE,
--                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
--                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
-- );
--
-- CREATE TABLE user_roles (
--                             user_id UUID NOT NULL,
--                             role_id UUID NOT NULL,
--
--                             CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
--
--                             CONSTRAINT fk_user_roles_user
--                                 FOREIGN KEY (user_id) REFERENCES users(id),
--
--                             CONSTRAINT fk_user_roles_role
--                                 FOREIGN KEY (role_id) REFERENCES roles(id)
-- );

-- Add new column to users table
ALTER TABLE users
    ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;

-- (Optional) If you want to rename constraints or enforce them explicitly,
-- you can add ALTER TABLE statements here instead of recreating user_roles.
-- Example:
ALTER TABLE user_roles
    ADD CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    ADD CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id);
