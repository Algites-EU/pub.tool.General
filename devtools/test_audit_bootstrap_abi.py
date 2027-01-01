import importlib.util
from pathlib import Path


def test_audit_identifies_removed_abi_and_keeps_missing_outputs_distinct(tmp_path):
    spec = importlib.util.spec_from_file_location(
        'audit_bootstrap_abi', Path(__file__).with_name('audit-bootstrap-abi.py'))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    product = tmp_path / 'pub.lib.General/model/src/product'
    consumer = tmp_path / 'pub.tool.General/consumer/src/product/python'
    for folder in (product / 'python.gen.boot', product / 'python.gen', product / 'java.gen.boot', consumer):
        folder.mkdir(parents=True)
    (product / 'python.gen.boot/old.py').write_text('class Old: pass\n', encoding='utf-8')
    (product / 'python.gen/new.py').write_text('class Owner:\n    class Old: pass\n', encoding='utf-8')
    (product / 'java.gen.boot/Old.java').write_text('public class Old {}\n', encoding='utf-8')
    (consumer / 'client.py').write_text('from old import Old\n', encoding='utf-8')
    rows = {row['language']: row for row in module.audit(tmp_path)}
    assert rows['python']['removed'] == ['old:Old']
    assert 'new:Owner.Old' in rows['python']['added']
    assert rows['python']['consumer_candidates']['old:Old'] == [
        'pub.tool.General/consumer/src/product/python/client.py:1']
    assert rows['java']['status'] == 'missing_generated_output'
    assert rows['java']['removed'] == []
