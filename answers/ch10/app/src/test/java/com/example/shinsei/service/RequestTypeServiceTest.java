package com.example.shinsei.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.shinsei.dto.RequestTypeForm;
import com.example.shinsei.dto.RequestTypeResponse;
import com.example.shinsei.entity.RequestType;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.repository.ApprovalRequestRepository;
import com.example.shinsei.repository.RequestTypeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

// RequestTypeService のテスト（ch08-03 の模範解答に、Ch10 で R-18（使われている種別は削除できない）のテストを足したもの）
@ExtendWith(MockitoExtension.class)
class RequestTypeServiceTest {

    @Mock
    private RequestTypeRepository requestTypeRepository;

    @Mock
    private ApprovalRequestRepository approvalRequestRepository;

    @InjectMocks
    private RequestTypeService requestTypeService;

    @Test
    @DisplayName("findAll：id 順の一覧を返す")
    void findAll() {
        when(requestTypeRepository.findAllByOrderByIdAsc()).thenReturn(List.of(
                requestType(1L, "EXPENSE", "経費精算", true, false), requestType(2L, "LEAVE", "休暇", false, true)));

        List<RequestTypeResponse> result = requestTypeService.findAll();

        assertThat(result).extracting(RequestTypeResponse::getCode).containsExactly("EXPENSE", "LEAVE");
    }

    @Test
    @DisplayName("findById：申請種別がなければ ResourceNotFoundException")
    void findById_notFound() {
        when(requestTypeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> requestTypeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("申請種別（ID: 99）が見つかりません");
    }

    @Test
    @DisplayName("create：コードが重複していなければ保存する")
    void create_success() {
        when(requestTypeRepository.existsByCode("TRAINING")).thenReturn(false);

        RequestTypeResponse result = requestTypeService.create(form("TRAINING", "研修参加", true, true));

        verify(requestTypeRepository).save(any(RequestType.class));
        assertThat(result.getCode()).isEqualTo("TRAINING");
        assertThat(result.isRequiresAmount()).isTrue();
    }

    @Test
    @DisplayName("create：コードが重複していれば ConflictException を投げ、保存しない（R-15）")
    void create_duplicate() {
        when(requestTypeRepository.existsByCode("EXPENSE")).thenReturn(true);

        assertThatThrownBy(() -> requestTypeService.create(form("EXPENSE", "経費", true, false)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("申請種別のコード EXPENSE はすでに使われています");
        verify(requestTypeRepository, never()).save(any());
    }

    @Test
    @DisplayName("update：自分以外に同じコードがなければ、値を書き換える")
    void update_success() {
        RequestType leave = requestType(2L, "LEAVE", "休暇", false, true);
        when(requestTypeRepository.findById(2L)).thenReturn(Optional.of(leave));
        when(requestTypeRepository.existsByCodeAndIdNot("LEAVE", 2L)).thenReturn(false);

        requestTypeService.update(2L, form("LEAVE", "休暇（有給）", false, true));

        assertThat(leave.getName()).isEqualTo("休暇（有給）");
    }

    @Test
    @DisplayName("update：自分以外に同じコードがあれば ConflictException")
    void update_duplicate() {
        when(requestTypeRepository.findById(2L)).thenReturn(Optional.of(requestType(2L, "LEAVE", "休暇", false, true)));
        when(requestTypeRepository.existsByCodeAndIdNot("EXPENSE", 2L)).thenReturn(true);

        assertThatThrownBy(() -> requestTypeService.update(2L, form("EXPENSE", "休暇", false, true)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("delete：使っている申請がなければ削除する")
    void delete_success() {
        RequestType training = requestType(4L, "TRAINING", "研修参加", true, true);
        when(requestTypeRepository.findById(4L)).thenReturn(Optional.of(training));
        when(approvalRequestRepository.existsByRequestTypeId(4L)).thenReturn(false);

        requestTypeService.delete(4L);

        verify(requestTypeRepository).delete(training);
    }

    @Test
    @DisplayName("delete：使っている申請があれば ConflictException を投げ、削除しない（R-18）")
    void delete_used() {
        when(requestTypeRepository.findById(1L)).thenReturn(Optional.of(requestType(1L, "EXPENSE", "経費精算", true, false)));
        when(approvalRequestRepository.existsByRequestTypeId(1L)).thenReturn(true);

        assertThatThrownBy(() -> requestTypeService.delete(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessage("この申請種別を使った申請があるため削除できません");
        verify(requestTypeRepository, never()).delete(any());
    }

    private static RequestType requestType(Long id, String code, String name, boolean amount, boolean period) {
        RequestType requestType = new RequestType(code, name, amount, period);
        ReflectionTestUtils.setField(requestType, "id", id);
        return requestType;
    }

    private static RequestTypeForm form(String code, String name, boolean amount, boolean period) {
        RequestTypeForm form = new RequestTypeForm();
        form.setCode(code);
        form.setName(name);
        form.setRequiresAmount(amount);
        form.setRequiresPeriod(period);
        return form;
    }
}
