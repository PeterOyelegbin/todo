#!/usr/bin/env groovy

def buildImage(String imageTag) {
    echo "building the application docker image with tag ${imageTag}..."
    withCredentials([usernamePassword(credentialsId: 'dockerhub-cred', passwordVariable: 'DOCKERHUB_PASSWORD', usernameVariable: 'DOCKERHUB_USERNAME')]) {
        sh "docker build -t peteroyelegbin/todo-fastapi:$imageTag ."
        sh 'echo "$DOCKERHUB_PASSWORD" | docker login -u "$DOCKERHUB_USERNAME" --password-stdin'
        sh "docker push peteroyelegbin/todo-fastapi:$imageTag"
        sh "docker rmi peteroyelegbin/todo-fastapi:$imageTag"
    }
}

def deployApp(String imageTag, String targetEnv) {
    // Map each environment to its server IP and DB URL credential ID
    def envConfig = [
        staging   : [host: 'ubuntu@your-staging-ip', dbCred: 'todoapp-staging-dburl', sshCredId: 'staging-server-ssh-key'],
        production: [host: 'ubuntu@your-prod-ip',    dbCred: 'todoapp-prod-dburl', sshCredId: 'prod-server-ssh-key']
    ]

    def target = envConfig[targetEnv]
    if (!target) {
        error "Unknown target environment: ${targetEnv}"
    }

    echo "Deploying tag ${imageTag} to ${targetEnv} (${target.host}) using key ${target.sshCredId}..."

    withCredentials([string(credentialsId: target.dbCred, variable: 'DATABASE_URL')]) {
        sshagent([target.sshCredId]) {
            sh """
                ssh -o StrictHostKeyChecking=no ${target.host} "
                    mkdir -p /opt/fastapi &&
                    printf 'DEBUG=False\\nDATABASE_URL=%s\\n' '\$DATABASE_URL' > /opt/fastapi/.env &&
                    chmod 600 /opt/fastapi/.env &&
                    docker pull peteroyelegbin/todo-fastapi:${imageTag} &&
                    docker stop todo-fastapi || true &&
                    docker rm todo-fastapi || true &&
                    docker run -d --name todo-fastapi \\
                      --restart unless-stopped -p 8000:8000 \\
                      --env-file /opt/fastapi/.env \\
                      peteroyelegbin/todo-fastapi:${imageTag}
                "
            """
        }
    }
}

// def deployApp(String imageTag, String targetEnv) {
//     // Map each environment to its server IP and DB URL credential ID
//     def envConfig = [
//         staging   : [host: 'ubuntu@your-staging-ip', dbCred: 'todoapp-staging-dburl', sshCredId: 'staging-server-ssh-key'],
//         production: [host: 'ubuntu@your-prod-ip',    dbCred: 'todoapp-prod-dburl', sshCredId: 'prod-server-ssh-key']
//     ]

//     def target = envConfig[targetEnv]
//     if (!target) {
//         error "Unknown target environment: ${targetEnv}"
//     }

//     echo "Deploying tag ${imageTag} to ${targetEnv} (${target.host}) using key ${target.sshCredId}..."

//     echo "deploying the application docker container..."
//     withCredentials([
//         string(credentialsId: target.dbCred, variable: 'DATABASE_URL'),
//         usernamePassword(credentialsId: target.sshCredId, usernameVariable: 'SSH_USER', passwordVariable: 'SSHPASS')
//     ]) {
//         sh """
//             sshpass -e ssh -o StrictHostKeyChecking=no ${target.host} \
//                 "docker pull peteroyelegbin/todo-fastapi:''' + imageTag + ''' && \
//                 docker stop todo-fastapi || true && \
//                  docker rm todo-fastapi || true && \
//                  docker run -d --name todo-fastapi \
//                    --restart unless-stopped -e DEBUG=False \
//                    -e DATABASE_URL='$DATABASE_URL' -p 8000:8000 \
//                    peteroyelegbin/todo-fastapi:''' + imageTag + '''"
//         """
//     }
// }

return this
