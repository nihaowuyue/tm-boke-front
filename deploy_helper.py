# @file 部署辅助脚本
# @desc 供 deploy.sh 账号密码方式调用，经 SSH 加密通道上传文件或执行命令；密码从 stdin 读取不落盘
# @author WorkBuddy
# @create 2026-12-23
# @version 1.0.0
import os
import subprocess
import sys

try:
    import paramiko
except ImportError:
    subprocess.check_call([sys.executable, '-m', 'pip', 'install', 'paramiko', '-q'])
    import paramiko


def connect(user, host, password):
    """建立 SSH 连接，密码经加密通道传输"""
    client = paramiko.SSHClient()
    client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    client.connect(host, username=user, password=password, timeout=15)
    return client


def upload(client, local, remote):
    """上传文件或目录内容，local 以 /. 结尾时表示上传目录内所有文件"""
    sftp = client.open_sftp()
    if local.endswith('/.'):
        src_dir = local[:-2]
        for root, _dirs, files in os.walk(src_dir):
            rel = os.path.relpath(root, src_dir)
            target_dir = remote if rel == '.' else remote.rstrip('/') + '/' + rel.replace('\\', '/')
            ensure_dir(sftp, target_dir)
            for name in files:
                local_file = os.path.join(root, name)
                sftp.put(local_file, target_dir.rstrip('/') + '/' + name)
    else:
        sftp.put(local, remote)
    sftp.close()


def ensure_dir(sftp, path):
    """递归创建远端目录"""
    parts = [p for p in path.split('/') if p]
    current = ''
    for part in parts:
        current += '/' + part
        try:
            sftp.stat(current)
        except IOError:
            sftp.mkdir(current)


def run(client, command):
    """执行远端命令，实时输出并把非零退出码透传"""
    _stdin, stdout, stderr = client.exec_command(command)
    for line in stdout:
        sys.stdout.write(line)
    for line in stderr:
        sys.stderr.write(line)
    code = stdout.channel.recv_exit_status()
    if code != 0:
        sys.exit(code)


def main():
    """入口：从 stdin 读密码，按参数分发 upload / run"""
    password = sys.stdin.readline().rstrip('\n')
    action, user, host = sys.argv[1], sys.argv[2], sys.argv[3]
    client = connect(user, host, password)
    try:
        if action == 'upload':
            upload(client, sys.argv[4], sys.argv[5])
        elif action == 'run':
            run(client, sys.argv[4])
    finally:
        client.close()


if __name__ == '__main__':
    main()
