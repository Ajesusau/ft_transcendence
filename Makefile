NAME		= transcendence
SRCS		= ./srcs/docker-compose.yml
ENV_FILE	= ./srcs/.env


all:
	@mkdir -p /home/${USER}/data/mariadb
	@docker compose -f $(SRCS) --env-file $(ENV_FILE) up -d --build

down:
	@docker compose -f $(SRCS) down

new: down all

clean: down
	@docker system prune -a -f

fclean:
	@docker stop $$(docker ps -qa) 2>/dev/null || true
	@docker system prune --all --force --volumes
	@docker network prune --force
	@docker volume prune --force

build-parallel:
	@docker compose -f $(SRCS) --env-file $(ENV_FILE) build --parallel


re: fclean all

debug:
	@mkdir -p /home/${USER}/data/mariadb
	@docker compose -f $(SRCS) --env-file $(ENV_FILE) up --build

.PHONY: all down new clean fclean re debug logs error-logs
