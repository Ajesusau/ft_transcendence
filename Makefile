NAME		= transcendence
SRCS		= ./srcs/docker-compose.yml
ENV_FILE	= ./srcs/.env


all:
	@docker compose -f $(SRCS) --env-file $(ENV_FILE) up -d --build

down:
	@docker compose -f $(SRCS) down

new: down all

clean: down
	@docker system prune -a -f

fclean:
	@docker compose -f $(SRCS) down -v 2>/dev/null || true
	@docker rm -f $$(docker ps -qa) 2>/dev/null || true
	@docker system prune --all --force --volumes

re: fclean all

debug:
	@docker compose -f $(SRCS) --env-file $(ENV_FILE) up --build

safe:
	@COMPOSE_PARALLEL_LIMIT=1 docker compose -f $(SRCS) --env-file $(ENV_FILE) up -d --build

.PHONY: all down new clean fclean re debug safe
