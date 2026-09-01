# Usamos una imagen de Node.js versión 20 basada en Alpine
FROM node:20-alpine

WORKDIR /app

COPY package*.json ./

# Instalamos las dependencias
RUN npm install

# Copiamos el resto de tu código
COPY .. .

# Exponemos el puerto de Vite
EXPOSE 5173

# Arrancamos Vite permitiendo que exponga la red (--host)
CMD ["npm", "run", "dev", "--", "--host"]