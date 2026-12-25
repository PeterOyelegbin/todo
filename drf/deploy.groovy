#!/usr/bin/env groovy

def deployApp(String imageName, String imageTag, String targetEnv) {
    // Map each environment to its server IP and DB URL credential ID
    def envConfig = [
        staging   : [host: 'ubuntu@16.16.98.202', sk: 'dj-secret-key', dbPass: 'dj-db-pass', sshCredId: 'staging-server-ssh-key'],
        production: [host: 'ubuntu@16.16.98.202', sk: 'dj-secret-key', dbPass: 'dj-db-pass', sshCredId: 'prod-server-ssh-key']
    ]

    def target = envConfig[targetEnv]
    if (!target) {
        error "Unknown target environment: ${targetEnv}"
    }

    echo "Deploying tag ${imageName}:${imageTag} to ${targetEnv} (${target.host}) using key ${target.sshCredId}..."

    withCredentials([
        string(credentialsId: target.sk, variable: 'SECRET_KEY'),
        string(credentialsId: target.dbPass, variable: 'DB_PASS')
    ]) {
        sshagent([target.sshCredId]) {
            sh """
                ssh -o StrictHostKeyChecking=no ${target.host} "
                    sudo mkdir -p /opt/${imageName} &&
                    printf 'SECRET_KEY=%s\\nDEBUG=False\\nDB_NAME=defaultdb\\nDB_HOST=gazing-python-6377.6wr.cockroachlabs.cloud\\nDB_USER=peter\\nDB_PORT=26257\\nDB_PASS=%s' '\$SECRET_KEY' '\$DB_PASS' | sudo tee /opt/${imageName}/.env &&
                    sudo chmod 600 /opt/${imageName}/.env &&
                    docker pull peteroyelegbin/${imageName}:${imageTag} &&
                    docker stop ${imageName} 2>/dev/null || true &&
                    docker rm ${imageName} || true &&
                    sudo docker run -d --name ${imageName} --restart unless-stopped -p 8002:8000 \\
                      --env-file /opt/${imageName}/.env peteroyelegbin/${imageName}:${imageTag}
                "
            """
        }
    }
}

return this
